package za.ac.cput.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import za.ac.cput.domain.MeterReading;
import java.util.List;
import java.util.Optional;
public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {
    Optional<MeterReading> findFirstByMeterIdOrderByRecordedAtDesc(int meterId);
    List<MeterReading> findTop100ByMeterIdOrderByRecordedAtDesc(int meterId);
    List<MeterReading> findByUserIdOrderByRecordedAtDesc(String userId);
    List<MeterReading> findByMeterIdOrderByRecordedAtDesc(int meterId);
}
