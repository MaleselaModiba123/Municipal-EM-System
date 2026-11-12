package za.ac.cput.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import za.ac.cput.domain.Alert;
import za.ac.cput.domain.MeterLinkRequest;
import za.ac.cput.domain.UsageRecord;
import za.ac.cput.domain.User;
import za.ac.cput.dto.resident.MeterRequestView;
import za.ac.cput.dto.resident.ProfileRequest;
import za.ac.cput.dto.resident.ResidentDashboard;
import za.ac.cput.repository.AlertRepository;
import za.ac.cput.repository.MeterLinkRequestRepository;
import za.ac.cput.repository.MeterReadingRepository;
import za.ac.cput.repository.SmartMeterRepository;

@Service
@Transactional(readOnly = true)
public class ResidentService {
    private static final ZoneId MUNICIPAL_ZONE = ZoneId.of("Africa/Johannesburg");

    private final UserService users;
    private final SmartMeterService meters;
    private final SmartMeterRepository meterRepository;
    private final UsageRecordService usage;
    private final MeterReadingRepository readings;
    private final AlertRepository alerts;
    private final MeterLinkService meterLinks;
    private final MeterLinkRequestRepository meterRequests;

    public ResidentService(UserService users, SmartMeterService meters,
            SmartMeterRepository meterRepository, UsageRecordService usage,
            MeterReadingRepository readings, AlertRepository alerts,
            MeterLinkService meterLinks, MeterLinkRequestRepository meterRequests) {
        this.users = users;
        this.meters = meters;
        this.meterRepository = meterRepository;
        this.usage = usage;
        this.readings = readings;
        this.alerts = alerts;
        this.meterLinks = meterLinks;
        this.meterRequests = meterRequests;
    }

    public ResidentDashboard dashboard(String userId, LocalDate startDate, LocalDate endDate) {
        if ((startDate == null) != (endDate == null)
                || (startDate != null && endDate.isBefore(startDate))) {
            throw new IllegalArgumentException("Supply both dates in chronological order.");
        }
        List<UsageRecord> records = startDate == null
                ? usage.findByUser(userId)
                : usage.findByUserForPeriod(userId, startDate, endDate);
        records = records.stream()
                .sorted(Comparator.comparing(record -> record.getPeriod().getEndDate()))
                .toList();
        double total = records.stream().mapToDouble(UsageRecord::getUsageKwh).sum();
        long days = records.stream().mapToLong(record -> record.getPeriod().lengthInDays()).sum();
        List<Alert> notifications = alerts.findByUserIdOrderByTimestampDesc(userId);
        LocalDateTime weekStart = LocalDateTime.now(MUNICIPAL_ZONE).minusDays(7);

        return new ResidentDashboard(
                meters.findByUser(userId), requests(userId), records,
                readings.findByUserIdOrderByRecordedAtDesc(userId),
                total, days == 0 ? 0 : total / days, notifications,
                notifications.stream().filter(alert -> !alert.isAcknowledged()).count(),
                notifications.stream().filter(alert -> alert.getTimestamp().isAfter(weekStart)).count());
    }

    @Transactional
    public Alert acknowledge(String userId, Integer alertId) {
        Alert alert = alerts.lockById(alertId)
                .filter(candidate -> userId.equals(candidate.getUserId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found."));
        if (!alert.isAcknowledged()) {
            alert.setAcknowledged(true);
            alert.setAcknowledgedAt(LocalDateTime.now(MUNICIPAL_ZONE));
        }
        return alerts.save(alert);
    }

    @Transactional
    public User updateProfile(String userId, ProfileRequest profile) {
        User current = users.read(userId);
        User changes = new User();
        changes.setName(profile.name());
        changes.setEmail(profile.email());
        changes.setZoneId(current.getZoneId());
        changes.setPassword(profile.password());
        User updated = users.update(userId, changes);
        updated.setAddress(profile.address());
        return updated;
    }

    @Transactional
    public MeterRequestView claimMeter(String userId, String meterNumber) {
        return requestView(meterLinks.submit(userId, meterNumber));
    }

    public List<MeterRequestView> requests(String userId) {
        return meterRequests.findByUserIdOrderByRequestedAtDesc(userId).stream()
                .map(this::requestView)
                .toList();
    }

    private MeterRequestView requestView(MeterLinkRequest request) {
        String number = meterRepository.findById(request.getMeterId()).orElseThrow().getMeterNumber();
        return new MeterRequestView(request.getRequestId(), number, request.getStatus(),
                request.getRequestedAt(), request.getReviewedAt(), request.getReviewNote());
    }
}
