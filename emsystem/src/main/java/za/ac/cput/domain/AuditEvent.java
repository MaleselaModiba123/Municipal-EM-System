package za.ac.cput.domain;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name = "audit_events") @Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuditEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long eventId;
    @Column(nullable = false, updatable = false) private String actor;
    @Column(nullable = false, updatable = false, length = 100) private String action;
    @Column(nullable = false, updatable = false, length = 100) private String resourceType;
    @Column(nullable = false, updatable = false) private String resourceId;
    @Column(nullable = false, updatable = false, length = 1000) private String detail;
    @Column(nullable = false, updatable = false) private LocalDateTime occurredAt;
    public AuditEvent(String actor, String action, String resourceType, String resourceId, String detail) {
        this.actor = actor; this.action = action; this.resourceType = resourceType;
        this.resourceId = resourceId; this.detail = detail;
        this.occurredAt = LocalDateTime.now(java.time.ZoneId.of("Africa/Johannesburg"));
    }
}
