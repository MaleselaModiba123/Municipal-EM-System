package za.ac.cput.repository;
import org.springframework.data.jpa.repository.*;
import za.ac.cput.domain.AuditEvent;
public interface AuditEventRepository extends JpaRepository<AuditEvent, Long>, JpaSpecificationExecutor<AuditEvent> {}
