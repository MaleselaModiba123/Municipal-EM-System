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

    @Column(nullable = false)
    private int zoneId;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String houseId;

    @Column(nullable = false)
    private double lastReadingKwh = 0.0;

    private LocalDateTime lastReadingAt;

    @Builder
    public SmartMeter(int zoneId, String houseId) {
        this.zoneId = zoneId;
        this.houseId = houseId;
        this.lastReadingKwh = 0.0;
    }

    public double requestReading() {
        return this.lastReadingKwh;
    }

    public void recordReading(double kwh) {
        if (kwh < 0)
            throw new IllegalArgumentException("Reading cannot be negative.");
        this.lastReadingKwh = kwh;
        this.lastReadingAt = LocalDateTime.now();
    }
}
