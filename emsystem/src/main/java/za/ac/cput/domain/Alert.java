package za.ac.cput.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false, nullable = false)
    private int alertId;

    @NotBlank
    @Column(nullable = false)
    private String type;

    @NotBlank
    @Column(nullable = false)
    private String message;

    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;

    @Column(length = 13)
    private String userId;

    private Integer meterId;

    @Column(nullable = false)
    private boolean acknowledged = false;

    private LocalDateTime acknowledgedAt;

    @Version
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private Long version;

    @Column(nullable = false) private boolean resolved = false;
    private LocalDateTime resolvedAt;
    private String resolvedBy;
    @Column(length = 1000) private String resolutionNote;

    @Builder
    public Alert(String type, String message) {
        this.type = type;
        this.message = message;
        this.timestamp = LocalDateTime.now(java.time.ZoneId.of("Africa/Johannesburg"));
    }

    /*
     * Jackson builds an incoming request body with the no-arg constructor and
     * setters, so the builder constructor above never runs for an alert created
     * through the REST API and the timestamp would be null. This guarantees the
     * value is set however the object was constructed.
     */
    @PrePersist
    protected void onCreate() {
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now(java.time.ZoneId.of("Africa/Johannesburg"));
        }
    }
}
