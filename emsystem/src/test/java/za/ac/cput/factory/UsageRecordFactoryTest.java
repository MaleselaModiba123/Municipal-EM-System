package za.ac.cput.factory;

import org.junit.jupiter.api.Test;
import za.ac.cput.domain.DateRange;
import za.ac.cput.domain.UsageRecord;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class UsageRecordFactoryTest {

    private static final DateRange PERIOD = DateRangeFactory.buildDateRange(
            LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30));

    @Test
    void buildUsageRecord() {
        UsageRecord usageRecord = UsageRecordFactory.buildUsageRecord("9001015800001", 10, PERIOD, 450.75);
        assertNotNull(usageRecord);
        System.out.println(usageRecord.toString());
    }

    @Test
    void buildUsageRecordWithFail() {
        UsageRecord usageRecord = UsageRecordFactory.buildUsageRecord("9001015800001", 10, null, -5.0);
        assertNull(usageRecord);
    }
}
