package za.ac.cput.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import za.ac.cput.domain.UsageRecord;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface UsageRecordRepository extends JpaRepository<UsageRecord, Integer> {

    List<UsageRecord> findByUserId(String userId);

    List<UsageRecord> findByMeterId(int meterId);

    List<UsageRecord> findByUserIdAndMeterId(String userId, int meterId);

    List<UsageRecord> findByUserIdAndPeriodStartDateGreaterThanEqualAndPeriodEndDateLessThanEqual(
            String userId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT SUM(u.usageKwh) FROM UsageRecord u WHERE u.userId = :userId")
    Double totalUsageForUser(@Param("userId") String userId);
}
