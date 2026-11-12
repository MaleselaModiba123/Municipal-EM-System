package za.ac.cput.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.ac.cput.domain.Alert;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Integer> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select a from Alert a where a.alertId = :id")
    java.util.Optional<Alert> lockById(@org.springframework.data.repository.query.Param("id") Integer id);

    List<Alert> findByUserIdOrderByTimestampDesc(String userId);

    List<Alert> findByType(String type);

    List<Alert> findAllByOrderByTimestampDesc();

    List<Alert> findByTimestampAfter(LocalDateTime timestamp);

}
