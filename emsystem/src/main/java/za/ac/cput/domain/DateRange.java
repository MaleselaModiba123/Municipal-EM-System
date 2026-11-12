package za.ac.cput.domain;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.time.LocalDate;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@ToString
public class DateRange {

    @jakarta.validation.constraints.NotNull
    private LocalDate startDate;
    @jakarta.validation.constraints.NotNull
    private LocalDate endDate;

    @Builder
    public DateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate))
            throw new IllegalArgumentException("End date cannot be before start date.");
        this.startDate = startDate;
        this.endDate = endDate;
    }

    @jakarta.validation.constraints.AssertTrue(message = "End date must be on or after start date.")
    public boolean isValid() { return startDate != null && endDate != null && !endDate.isBefore(startDate); }

    public boolean contains(LocalDate date) {
        return date != null
                && !date.isBefore(startDate)
                && !date.isAfter(endDate);
    }

    public long lengthInDays() {
        if (!isValid()) throw new IllegalArgumentException("Invalid date range.");
        return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }
}
