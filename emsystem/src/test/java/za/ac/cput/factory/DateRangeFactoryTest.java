package za.ac.cput.factory;

import org.junit.jupiter.api.Test;
import za.ac.cput.domain.DateRange;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class DateRangeFactoryTest {

    @Test
    void buildDateRange() {
        DateRange dateRange = DateRangeFactory.buildDateRange(
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30));
        assertNotNull(dateRange);
        System.out.println(dateRange.toString());
    }

    @Test
    void buildDateRangeWithFail() {
        // End date is before the start date
        DateRange dateRange = DateRangeFactory.buildDateRange(
                LocalDate.of(2026, 6, 30), LocalDate.of(2026, 6, 1));
        assertNull(dateRange);
    }
}
