package za.ac.cput.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "meter_readings", uniqueConstraints = @UniqueConstraint(columnNames = {"meter_id", "reading_date"}))
@Getter @Setter @NoArgsConstructor
public class MeterReading {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long readingId;
    @Column(name = "meter_id", nullable = false) private int meterId;
    @Column(length = 13) private String userId;
    @Column(nullable = false) private int assignmentVersion;
    @Column(nullable = false) private double cumulativeKwh;
    @Column(nullable = false) private LocalDateTime recordedAt;
    @Column(name = "reading_date", nullable = false) private java.time.LocalDate readingDate;
}
