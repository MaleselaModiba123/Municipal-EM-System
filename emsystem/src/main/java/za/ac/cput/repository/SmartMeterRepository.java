package za.ac.cput.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.ac.cput.domain.SmartMeter;

import java.util.List;
import java.util.Optional;

@Repository
public interface SmartMeterRepository extends JpaRepository<SmartMeter, Integer> {

    Optional<SmartMeter> findByHouseId(String houseId);

    List<SmartMeter> findByZoneId(int zoneId);

    boolean existsByHouseId(String houseId);
}
