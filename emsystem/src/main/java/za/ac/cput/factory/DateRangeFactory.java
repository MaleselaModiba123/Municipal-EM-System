package za.ac.cput.factory;

import za.ac.cput.domain.DateRange;
import za.ac.cput.util.Helper;

import java.time.LocalDate;

public class DateRangeFactory {
    public static DateRange buildDateRange(LocalDate startDate, LocalDate endDate) {
        if (!Helper.isValidDateRange(startDate, endDate)) {
            return null;
        }
        return DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }
}
