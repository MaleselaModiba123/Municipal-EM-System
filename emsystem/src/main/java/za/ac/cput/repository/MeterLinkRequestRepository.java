package za.ac.cput.repository;
import za.ac.cput.domain.MeterLinkRequest;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import java.util.*;
public interface MeterLinkRequestRepository extends JpaRepository<MeterLinkRequest, Long> {
    List<MeterLinkRequest> findByUserIdOrderByRequestedAtDesc(String userId);
    Optional<MeterLinkRequest> findByPendingUserId(String userId);
    Optional<MeterLinkRequest> findByPendingMeterId(Integer meterId);
    long countByStatus(MeterLinkRequest.Status status);
    Page<MeterLinkRequest> findByStatus(MeterLinkRequest.Status status, Pageable pageable);
    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from MeterLinkRequest r where r.requestId = :id")
    Optional<MeterLinkRequest> lockById(@Param("id") Long id);
}
