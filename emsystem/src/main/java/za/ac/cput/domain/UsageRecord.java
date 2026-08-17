package za.ac.cput.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Entity
@Table(name = "usage_records")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class UsageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false, nullable = false)
    private int usageId;

    @Column(nullable = false)
    private int userId;

    @Column(nullable = false)
    private int meterId;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "startDate", column = @Column(name = "period_start")),
            @AttributeOverride(name = "endDate", column = @Column(name = "period_end"))
    })
    private DateRange period;

    @PositiveOrZero
    @Column(nullable = false)
    private double usageKwh;

    @Builder
    public UsageRecord(int userId, int meterId, DateRange period, double usageKwh) {
        this.userId = userId;
        this.meterId = meterId;
        this.period = period;
        this.usageKwh = usageKwh;
    }

    public double averageDailyUsage() {
        if (period == null || period.lengthInDays() == 0)
            return 0.0;
        return usageKwh / period.lengthInDays();
    }
}
