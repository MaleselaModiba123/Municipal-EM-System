package za.ac.cput.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.ac.cput.domain.Alert;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Integer> {

    List<Alert> findByType(String type);

    List<Alert> findAllByOrderByTimestampDesc();

    List<Alert> findByTimestampAfter(LocalDateTime timestamp);

}
