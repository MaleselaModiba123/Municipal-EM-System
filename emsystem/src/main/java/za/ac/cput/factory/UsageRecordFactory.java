package za.ac.cput.factory;

import za.ac.cput.domain.DateRange;
import za.ac.cput.domain.UsageRecord;
import za.ac.cput.util.Helper;

public class UsageRecordFactory {
    public static UsageRecord buildUsageRecord(int userId, int meterId, DateRange period, double usageKwh) {
        if (
                Helper.isIntNotValid(userId) ||
                        Helper.isIntNotValid(meterId) ||
                        period == null ||
                        Helper.isDoubleNotValid(usageKwh)
        ) {
            return null;
        }
        return UsageRecord.builder()
                .userId(userId)
                .meterId(meterId)
                .period(period)
                .usageKwh(usageKwh)
                .build();
    }
}
