package za.ac.cput.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import za.ac.cput.domain.MeterLinkRequest;
import za.ac.cput.domain.MeterStatus;
import za.ac.cput.domain.SmartMeter;
import za.ac.cput.domain.User;
import za.ac.cput.repository.MeterLinkRequestRepository;
import za.ac.cput.repository.SmartMeterRepository;
import za.ac.cput.repository.UserRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;

@Service
public class MeterLinkService {
    private static final ZoneId MUNICIPAL_ZONE = ZoneId.of("Africa/Johannesburg");

    private final MeterLinkRequestRepository requests;
    private final SmartMeterRepository meters;
    private final UserRepository users;
    private final SmartMeterService meterService;
    private final AuditService audit;

    public MeterLinkService(MeterLinkRequestRepository requests, SmartMeterRepository meters, UserRepository users,
                            SmartMeterService meterService, AuditService audit) {
        this.requests = requests;
        this.meters = meters;
        this.users = users;
        this.meterService = meterService;
        this.audit = audit;
    }

    @Transactional
    public MeterLinkRequest submit(String userId, String meterNumber) {
        if (meterNumber == null || meterNumber.isBlank()) {
            throw new IllegalArgumentException("Meter number is required.");
        }
        SmartMeter meter = meters.lockByMeterNumber(meterNumber.trim().toUpperCase(Locale.ROOT))
            .orElseThrow(() -> new IllegalArgumentException("Meter is not provisioned. Contact the municipality."));
        User user = users.findById(userId).orElseThrow(() -> new IllegalArgumentException("Resident not found."));
        if (!"RESIDENT".equals(user.getRole())) {
            throw new IllegalArgumentException("Only resident accounts can request a meter.");
        }
        if (meter.getStatus() != MeterStatus.INACTIVE) {
            throw new IllegalStateException("This meter is not available for assignment.");
        }
        if (meter.isAssigned() || meters.existsByUserId(userId)) {
            throw new IllegalStateException("The resident or meter already has an assignment.");
        }
        if (meter.getZoneId() != user.getZoneId()) {
            throw new IllegalArgumentException("The selected area must match the meter area.");
        }
        var ownPending = requests.findByPendingUserId(userId);
        if (ownPending.isPresent()) {
            if (ownPending.get().getMeterId() == meter.getMeterId()) {
                return ownPending.get();
            }
            throw new IllegalStateException("A meter request is already awaiting review.");
        }
        if (requests.findByPendingMeterId(meter.getMeterId()).isPresent()) {
            throw new IllegalStateException("This meter already has a request awaiting review.");
        }
        MeterLinkRequest request = new MeterLinkRequest();
        request.setUserId(userId);
        request.setMeterId(meter.getMeterId());
        request.setPendingUserId(userId);
        request.setPendingMeterId(meter.getMeterId());
        request.setRequestedAt(LocalDateTime.now(MUNICIPAL_ZONE));
        requests.saveAndFlush(request);
        audit.record("METER_LINK_REQUESTED", "METER_REQUEST", request.getRequestId(), "Meter " + meter.getMeterNumber() + " requested; ownership unchanged.");
        return request;
    }

    @Transactional
    public MeterLinkRequest review(Long id, boolean approve, String note) {
        if (note == null || note.isBlank() || note.length() > 1000) {
            throw new IllegalArgumentException("A review reason of 1–1000 characters is required.");
        }
        MeterLinkRequest request = requests.lockById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found."));
        if (request.getStatus() != MeterLinkRequest.Status.PENDING) {
            throw new IllegalStateException("This request has already been reviewed.");
        }
        if (approve) {
            meterService.assignToUser(request.getMeterId(), request.getUserId());
        }
        request.setStatus(approve ? MeterLinkRequest.Status.APPROVED : MeterLinkRequest.Status.REJECTED);
        request.setPendingMeterId(null);
        request.setPendingUserId(null);
        request.setReviewedAt(LocalDateTime.now(MUNICIPAL_ZONE));
        request.setReviewedBy(audit.actor());
        request.setReviewNote(note.trim());
        audit.record(approve ? "METER_LINK_APPROVED" : "METER_LINK_REJECTED", "METER_REQUEST", id, note.trim());
        return requests.save(request);
    }
}
