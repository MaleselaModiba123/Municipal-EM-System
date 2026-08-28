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

    @Autowired
    UsageRecordService(UsageRecordRepository usageRecordRepository) {
        this.usageRecordRepository = usageRecordRepository;
    }

    @Override
    public UsageRecord create(UsageRecord usageRecord) {
        return usageRecordRepository.save(usageRecord);
    }

    @Override
    public UsageRecord read(Integer usageId) {
        return usageRecordRepository.findById(usageId).orElse(null);
    }

    @Override
    public UsageRecord update(Integer usageId, UsageRecord usageRecord) {
        UsageRecord existing = read(usageId);
        if (existing == null) {
            return null;
        }
        existing.setUserId(usageRecord.getUserId());
        existing.setMeterId(usageRecord.getMeterId());
        existing.setPeriod(usageRecord.getPeriod());
        existing.setUsageKwh(usageRecord.getUsageKwh());
        return usageRecordRepository.save(existing);
    }

    @Override
    public void delete(Integer usageId) {
        usageRecordRepository.deleteById(usageId);
    }

    @Override
    public List<UsageRecord> getAll() {
        return usageRecordRepository.findAll();
    }

    public List<UsageRecord> findByUser(int userId) {
        return usageRecordRepository.findByUserId(userId);
    }

    public List<UsageRecord> findByMeter(int meterId) {
        return usageRecordRepository.findByMeterId(meterId);
    }

    public List<UsageRecord> findByUserForPeriod(int userId, LocalDate startDate, LocalDate endDate) {
        return usageRecordRepository
                .findByUserIdAndPeriodStartDateGreaterThanEqualAndPeriodEndDateLessThanEqual(
                        userId, startDate, endDate);
    }

    /*
     * Figures shown on the dashboard. The repository returns null when the user
     * has no records at all, so that is normalised to 0.
     */
    public double totalUsageForUser(int userId) {
        Double total = usageRecordRepository.totalUsageForUser(userId);
        return total == null ? 0.0 : total;
    }

    public double averageDailyUsageForUser(int userId) {
        List<UsageRecord> records = findByUser(userId);
        if (records.isEmpty()) {
            return 0.0;
        }
        return records.stream()
                .mapToDouble(UsageRecord::averageDailyUsage)
                .average()
                .orElse(0.0);
    }

    public UsageRecord latestForUser(int userId) {
        return findByUser(userId).stream()
                .filter(r -> r.getPeriod() != null && r.getPeriod().getEndDate() != null)
                .max((a, b) -> a.getPeriod().getEndDate().compareTo(b.getPeriod().getEndDate()))
                .orElse(null);
    }
}
