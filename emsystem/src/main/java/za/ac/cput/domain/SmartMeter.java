package za.ac.cput.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "smart_meters")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class SmartMeter {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false, nullable = false)
    private int meterId;

    @NotBlank
    @Column(nullable = false, unique = true, updatable = false)
    private String meterNumber;

    @Column(nullable = false)
    private int zoneId;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String houseId;

    @Column(unique = true, length = 13)
    private String userId;

    @Column(nullable = false)
    private double lastReadingKwh = 0.0;

    private LocalDateTime lastReadingAt;

    @Version
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private Long rowVersion;

    @Column(nullable = false)
    private int assignmentVersion = 0;

    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private MeterStatus status = MeterStatus.INACTIVE;

    @Builder
    public SmartMeter(String meterNumber, int zoneId, String houseId, String userId) {
        this.meterNumber = meterNumber;
        this.zoneId = zoneId;
        this.houseId = houseId;
        this.userId = userId;
        this.status = isAssigned() ? MeterStatus.ACTIVE : MeterStatus.INACTIVE;
        this.lastReadingKwh = 0.0;
    }

    public boolean isAssigned() {
        return this.userId != null && !this.userId.isBlank();
    }

    public double requestReading() {
        return this.lastReadingKwh;
    }

    public void recordReading(double kwh) {
        if (!Double.isFinite(kwh) || kwh < 0)
            throw new IllegalArgumentException("Reading cannot be negative.");
        this.lastReadingKwh = kwh;
        this.lastReadingAt = LocalDateTime.now(java.time.ZoneId.of("Africa/Johannesburg"));
    }
}
