package za.ac.cput.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import za.ac.cput.domain.AuditEvent;
import za.ac.cput.repository.AuditEventRepository;
@Service
public class AuditService {
    private final AuditEventRepository events;
    public AuditService(AuditEventRepository events) { this.events = events; }
    public String actor() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken ? "SYSTEM" : auth.getName();
    }
    @Transactional
    public void record(String action, String type, Object id, String detail) {
        events.save(new AuditEvent(actor(), action, type, String.valueOf(id), detail));
    }
}
