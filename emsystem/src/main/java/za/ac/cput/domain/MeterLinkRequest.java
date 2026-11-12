package za.ac.cput.domain;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name = "meter_link_requests") @Getter @Setter @NoArgsConstructor
public class MeterLinkRequest {
    public enum Status { PENDING, APPROVED, REJECTED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long requestId;
    @Column(nullable = false, length = 13) private String userId;
    @Column(nullable = false) private int meterId;
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 32) private Status status = Status.PENDING;
    @Column(nullable = false) private LocalDateTime requestedAt;
    private LocalDateTime reviewedAt;
    private String reviewedBy;
    @Column(length = 1000) private String reviewNote;
    @Column(unique = true, length = 13) private String pendingUserId;
    @Column(unique = true) private Integer pendingMeterId;
    @Version private Long version;
}
