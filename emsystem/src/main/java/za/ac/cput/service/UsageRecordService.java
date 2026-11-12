package za.ac.cput.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.domain.UsageRecord;
import za.ac.cput.repository.UsageRecordRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class UsageRecordService implements IUsageRecordService {

    private final UsageRecordRepository usageRecordRepository;
    private final za.ac.cput.repository.SmartMeterRepository meters;
    private final AuditService audit;

    @Autowired
    UsageRecordService(UsageRecordRepository usageRecordRepository, za.ac.cput.repository.SmartMeterRepository meters, AuditService audit) {
        this.usageRecordRepository = usageRecordRepository; this.meters = meters; this.audit = audit;
    }

    private void validate(UsageRecord record, Integer ignoreId) {
        if (!za.ac.cput.util.Helper.isValidUserId(record.getUserId()) || record.getPeriod() == null || !record.getPeriod().isValid()
                || !Double.isFinite(record.getUsageKwh()) || record.getUsageKwh() < 0)
            throw new IllegalArgumentException("Valid user, dates and nonnegative finite consumption are required.");
        var meter = meters.lockById(record.getMeterId()).orElseThrow(() -> new IllegalArgumentException("Meter not found."));
        record.setZoneId(meter.getZoneId());
        if (!record.getUserId().equals(meter.getUserId())) throw new IllegalArgumentException("Usage user must own the meter.");
        boolean overlaps = usageRecordRepository.findByMeterId(record.getMeterId()).stream()
            .filter(r -> ignoreId == null || r.getUsageId() != ignoreId.intValue())
            .anyMatch(r -> !r.getPeriod().getEndDate().isBefore(record.getPeriod().getStartDate())
                && !r.getPeriod().getStartDate().isAfter(record.getPeriod().getEndDate()));
        if (overlaps) throw new IllegalStateException("Usage periods for a meter cannot overlap.");
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public UsageRecord create(UsageRecord usageRecord) {
        usageRecord.setUsageId(0);
        validate(usageRecord, null);
        UsageRecord saved = usageRecordRepository.save(usageRecord);
        audit.record("USAGE_CREATED", "USAGE", saved.getUsageId(), "Administrative consumption interval created.");
        return saved;
    }

    @Override
    public UsageRecord read(Integer usageId) {
        return usageRecordRepository.findById(usageId).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Resource not found."));
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public UsageRecord update(Integer usageId, UsageRecord usageRecord) {
        UsageRecord existing = read(usageId);
        validate(usageRecord, usageId);
        existing.setUserId(usageRecord.getUserId());
        if (existing.getMeterId() != usageRecord.getMeterId()) existing.setZoneId(usageRecord.getZoneId());
        existing.setMeterId(usageRecord.getMeterId());
        existing.setPeriod(usageRecord.getPeriod());
        existing.setUsageKwh(usageRecord.getUsageKwh());
        UsageRecord saved = usageRecordRepository.save(existing);
        audit.record("USAGE_UPDATED", "USAGE", usageId, "Administrative consumption interval corrected.");
        return saved;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void delete(Integer usageId) {
        read(usageId);
        usageRecordRepository.deleteById(usageId);
        audit.record("USAGE_DELETED", "USAGE", usageId, "Administrative consumption interval deleted.");
    }

    @Override
    public List<UsageRecord> getAll() {
        return usageRecordRepository.findAll();
    }

    public List<UsageRecord> findByUser(String userId) {
        return usageRecordRepository.findByUserId(userId);
    }

    public List<UsageRecord> findByMeter(int meterId) {
        return usageRecordRepository.findByMeterId(meterId);
    }

    public List<UsageRecord> findByUserForPeriod(String userId, LocalDate startDate, LocalDate endDate) {
        if (!za.ac.cput.util.Helper.isValidDateRange(startDate, endDate)) throw new IllegalArgumentException("Invalid date range.");
        return usageRecordRepository
                .findByUserIdAndPeriodStartDateGreaterThanEqualAndPeriodEndDateLessThanEqual(
                        userId, startDate, endDate);
    }

    /*
     * Figures shown on the dashboard. The repository returns null when the user
     * has no records at all, so that is normalised to 0.
     */
    public double totalUsageForUser(String userId) {
        Double total = usageRecordRepository.totalUsageForUser(userId);
        return total == null ? 0.0 : total;
    }

    public double averageDailyUsageForUser(String userId) {
        List<UsageRecord> records = findByUser(userId);
        if (records.isEmpty()) {
            return 0.0;
        }
        long days = records.stream().mapToLong(r -> r.getPeriod().lengthInDays()).sum();
        return days == 0 ? 0 : records.stream().mapToDouble(UsageRecord::getUsageKwh).sum() / days;
    }

    public UsageRecord latestForUser(String userId) {
        return findByUser(userId).stream()
                .filter(r -> r.getPeriod() != null && r.getPeriod().getEndDate() != null)
                .max((a, b) -> a.getPeriod().getEndDate().compareTo(b.getPeriod().getEndDate()))
                .orElse(null);
    }
}
