package za.ac.cput.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import za.ac.cput.domain.*;
import za.ac.cput.repository.*;
import java.time.*;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class MunicipalService {
    public record PageResult<T>(List<T> items, int page, int totalPages, long totalElements) {
        public static <T> PageResult<T> from(Page<T> page) {
            return new PageResult<>(page.getContent(), page.getNumber(), page.getTotalPages(), page.getTotalElements());
        }
    }
    public record AreaSummary(int zoneId, String area, String district, long meterCount, double totalKwh) {}
    public record MeterView(int meterId, String meterNumber, String houseId, int zoneId, String area,
        String userId, String ownerName, MeterStatus status, double lastReadingKwh, LocalDateTime lastReadingAt) {}
    public record RequestView(Long requestId, String userId, String residentName, String address,
        int meterId, String meterNumber, String propertyReference, int zoneId, String area,
        MeterLinkRequest.Status status, LocalDateTime requestedAt, LocalDateTime reviewedAt, String reviewedBy, String reviewNote) {}
    public record MeterDetail(MeterView meter, List<MeterReading> readings, List<UsageRecord> usage) {}
    private final SmartMeterRepository meters;
    private final ZoneRepository zones;
    private final UserRepository users;
    private final UsageRecordRepository usage;
    private final MeterReadingRepository readings;
    private final AlertRepository alerts;
    private final MeterLinkRequestRepository requests;
    private final AuditEventRepository events;
    private final AuditService audit;
    private final int staleDays;

    public MunicipalService(SmartMeterRepository meters, ZoneRepository zones, UserRepository users,
            UsageRecordRepository usage, MeterReadingRepository readings, AlertRepository alerts,
            MeterLinkRequestRepository requests, AuditEventRepository events, AuditService audit,
            @Value("${app.monitoring.stale-after-days:2}") int staleDays) {
        this.meters = meters; this.zones = zones; this.users = users; this.usage = usage;
        this.readings = readings; this.alerts = alerts; this.requests = requests; this.events = events;
        this.audit = audit; this.staleDays = staleDays;
        if (staleDays < 1) throw new IllegalArgumentException("Stale reading threshold must be at least one day.");
    }
    public Map<String, Object> dashboard(LocalDate start, LocalDate end) {
        LocalDate today = LocalDate.now(ZoneId.of("Africa/Johannesburg"));
        if (start == null && end == null) { start = today.withDayOfMonth(1); end = today; }
        if (start == null || end == null || end.isBefore(start)) throw new IllegalArgumentException("Supply both dates in chronological order.");
        final LocalDate from = start, to = end;
        var devices = meters.findAll();
        var records = usage.findAll().stream().filter(r -> !r.getPeriod().getStartDate().isBefore(from)
                && !r.getPeriod().getEndDate().isAfter(to)).toList();
        var areaSummaries = zones.findAll(Sort.by("area")).stream().map(z -> new AreaSummary(z.getZoneId(), z.getArea(), z.getDistrict(),
            devices.stream().filter(m -> m.getZoneId() == z.getZoneId()).count(),
            records.stream().filter(r -> r.getZoneId() == z.getZoneId())
                .mapToDouble(UsageRecord::getUsageKwh).sum())).toList();
        LocalDateTime cutoff = LocalDateTime.now(ZoneId.of("Africa/Johannesburg")).minusDays(staleDays);
        var activeAlerts = alerts.findAllByOrderByTimestampDesc().stream().filter(a -> !a.isResolved()).toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("startDate", start); result.put("endDate", end);
        result.put("residents", users.findAll().stream().filter(u -> "RESIDENT".equals(u.getRole())).count());
        result.put("totalMeters", devices.size()); result.put("assignedMeters", devices.stream().filter(SmartMeter::isAssigned).count());
        result.put("unassignedMeters", devices.stream().filter(m -> !m.isAssigned()).count());
        result.put("faultyMeters", devices.stream().filter(m -> m.getStatus() == MeterStatus.FAULTY).count());
        result.put("neverReadMeters", devices.stream().filter(m -> m.getStatus() == MeterStatus.ACTIVE && m.getLastReadingAt() == null).count());
        result.put("staleMeters", devices.stream().filter(m -> m.getStatus() == MeterStatus.ACTIVE && m.getLastReadingAt() != null && m.getLastReadingAt().isBefore(cutoff)).count());
        result.put("staleAfterDays", staleDays); result.put("activeAlerts", activeAlerts.size());
        result.put("pendingRequests", requests.countByStatus(MeterLinkRequest.Status.PENDING));
        result.put("totalKwh", records.stream().mapToDouble(UsageRecord::getUsageKwh).sum());
        result.put("areas", areaSummaries); result.put("alerts", activeAlerts.stream().limit(20).toList());
        return result;
    }
    public PageResult<MeterView> inventory(String query, Integer zoneId, MeterStatus status, String assignment,
                                           String readingState, int page, int size) {
        if (zoneId != null && !zones.existsById(zoneId)) throw new IllegalArgumentException("Area not found.");
        if (assignment != null && !Set.of("assigned", "unassigned").contains(assignment)) throw new IllegalArgumentException("Invalid assignment filter.");
        if (readingState != null && !Set.of("missing", "stale", "recent").contains(readingState)) throw new IllegalArgumentException("Invalid reading filter.");
        Specification<SmartMeter> spec = (root, criteria, cb) -> {
            var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase(Locale.ROOT).replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
                predicates.add(cb.or(cb.like(cb.lower(root.get("meterNumber")), pattern, '\\'), cb.like(cb.lower(root.get("houseId")), pattern, '\\')));
            }
            if (zoneId != null) predicates.add(cb.equal(root.get("zoneId"), zoneId));
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if ("assigned".equals(assignment)) predicates.add(cb.isNotNull(root.get("userId")));
            if ("unassigned".equals(assignment)) predicates.add(cb.isNull(root.get("userId")));
            LocalDateTime cutoff = LocalDateTime.now(ZoneId.of("Africa/Johannesburg")).minusDays(staleDays);
            if ("missing".equals(readingState)) predicates.add(cb.isNull(root.get("lastReadingAt")));
            if ("stale".equals(readingState)) predicates.add(cb.lessThan(root.get("lastReadingAt"), cutoff));
            if ("recent".equals(readingState)) predicates.add(cb.greaterThanOrEqualTo(root.get("lastReadingAt"), cutoff));
            return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
        return PageResult.from(meters.findAll(spec, pageable(page, size, Sort.by("meterNumber"))).map(this::meterView));
    }
    private MeterView meterView(SmartMeter meter) {
        String area = zones.findById(meter.getZoneId()).map(Zone::getArea).orElse("Unknown area");
        String owner = meter.isAssigned() ? users.findById(meter.getUserId()).map(User::getName).orElse("Unknown resident") : null;
        return new MeterView(meter.getMeterId(), meter.getMeterNumber(), meter.getHouseId(), meter.getZoneId(), area,
            meter.getUserId(), owner, meter.getStatus(), meter.getLastReadingKwh(), meter.getLastReadingAt());
    }
    public MeterDetail detail(Integer id) {
        SmartMeter meter = meters.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Meter not found."));
        return new MeterDetail(meterView(meter), readings.findTop100ByMeterIdOrderByRecordedAtDesc(id),
            usage.findByMeterId(id).stream().sorted(Comparator.comparing((UsageRecord r) -> r.getPeriod().getEndDate()).reversed()).limit(100).toList());
    }
    @Transactional
    public MeterView status(Integer id, MeterStatus status, String reason) {
        if (status == null || reason == null || reason.isBlank() || reason.length() > 900) throw new IllegalArgumentException("A status and reason of 1–900 characters are required.");
        SmartMeter meter = meters.lockById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Meter not found."));
        if (status == MeterStatus.RETIRED && meter.isAssigned()) throw new IllegalStateException("Release the assignment before retiring a meter.");
        if (status == MeterStatus.ACTIVE && !meter.isAssigned()) throw new IllegalStateException("Assign the meter to a resident before activating it.");
        if (status == MeterStatus.INACTIVE && meter.isAssigned()) throw new IllegalStateException("Release the resident assignment before making the meter inactive.");
        MeterStatus before = meter.getStatus();
        if (before != status) {
            meter.setStatus(status); meters.save(meter);
            audit.record("METER_STATUS_CHANGED", "METER", id, before + " → " + status + ": " + reason.trim());
        }
        return meterView(meter);
    }
    public PageResult<RequestView> requests(MeterLinkRequest.Status status, int page, int size) {
        var pageable = pageable(page, size, Sort.by(Sort.Direction.DESC, "requestedAt", "requestId"));
        var result = status == null ? requests.findAll(pageable) : requests.findByStatus(status, pageable);
        return PageResult.from(result.map(this::requestView));
    }
    public RequestView requestView(MeterLinkRequest request) {
        User user = users.findById(request.getUserId()).orElseThrow();
        SmartMeter meter = meters.findById(request.getMeterId()).orElseThrow();
        String area = zones.findById(user.getZoneId()).map(Zone::getArea).orElse("Unknown");
        return new RequestView(request.getRequestId(), user.getUserId(), user.getName(), user.getAddress() == null ? "Not provided" : user.getAddress().getFullAddress(),
            meter.getMeterId(), meter.getMeterNumber(), meter.getHouseId(), user.getZoneId(), area, request.getStatus(),
            request.getRequestedAt(), request.getReviewedAt(), request.getReviewedBy(), request.getReviewNote());
    }
    public PageResult<AuditEvent> history(String action, String actor, int page, int size) {
        Specification<AuditEvent> spec = (root, query, cb) -> {
            var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();
            if (action != null && !action.isBlank()) predicates.add(cb.equal(root.get("action"), action.trim()));
            if (actor != null && !actor.isBlank()) predicates.add(cb.equal(root.get("actor"), actor.trim()));
            return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
        return PageResult.from(events.findAll(spec, pageable(page, size, Sort.by(Sort.Direction.DESC, "occurredAt", "eventId"))));
    }
    @Transactional
    public Alert resolve(Integer id, String note) {
        if (note == null || note.isBlank() || note.length() > 1000) throw new IllegalArgumentException("A resolution note of 1–1000 characters is required.");
        Alert alert = alerts.lockById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found."));
        if (!alert.isResolved()) {
            alert.setResolved(true); alert.setResolvedAt(LocalDateTime.now(ZoneId.of("Africa/Johannesburg")));
            alert.setResolvedBy(audit.actor()); alert.setResolutionNote(note.trim());
            alerts.save(alert); audit.record("ALERT_RESOLVED", "ALERT", id, note.trim());
        }
        return alert;
    }
    private Pageable pageable(int page, int size, Sort sort) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("Page must be nonnegative and size must be 1–100.");
        return PageRequest.of(page, size, sort);
    }
}
