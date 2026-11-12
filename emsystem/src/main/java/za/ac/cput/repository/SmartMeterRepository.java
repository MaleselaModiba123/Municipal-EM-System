package za.ac.cput.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.ac.cput.domain.SmartMeter;

import java.util.List;
import java.util.Optional;

@Repository
public interface SmartMeterRepository extends JpaRepository<SmartMeter, Integer>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<SmartMeter> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select m from SmartMeter m where m.meterNumber = :number")
    Optional<SmartMeter> lockByMeterNumber(@org.springframework.data.repository.query.Param("number") String number);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select m from SmartMeter m where m.meterId = :id")
    Optional<SmartMeter> lockById(@org.springframework.data.repository.query.Param("id") Integer id);

    Optional<SmartMeter> findByMeterNumber(String meterNumber);

    boolean existsByMeterNumber(String meterNumber);

    Optional<SmartMeter> findByHouseId(String houseId);

    List<SmartMeter> findByZoneId(int zoneId);

    boolean existsByHouseId(String houseId);

    Optional<SmartMeter> findByUserId(String userId);

    boolean existsByUserId(String userId);

    List<SmartMeter> findByUserIdIsNull();
}
