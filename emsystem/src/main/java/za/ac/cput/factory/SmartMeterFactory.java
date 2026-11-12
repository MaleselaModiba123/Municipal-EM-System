package za.ac.cput.factory;

import za.ac.cput.domain.SmartMeter;
import za.ac.cput.util.Helper;

public class SmartMeterFactory {

    // Creates an unassigned meter — installed but not yet claimed by an account holder
    public static SmartMeter buildSmartMeter(String meterNumber, int zoneId, String houseId) {
        return buildSmartMeter(meterNumber, zoneId, houseId, null);
    }

    public static SmartMeter buildSmartMeter(String meterNumber, int zoneId,
                                             String houseId, String userId) {
        if (
                Helper.isNullOrEmpty(meterNumber) ||
                        Helper.isIntNotValid(zoneId) ||
                        Helper.isNullOrEmpty(houseId)
        ) {
            return null;
        }
        // A user ID is optional, but when supplied it must be a valid 13-digit ID
        if (userId != null && !Helper.isValidUserId(userId)) {
            return null;
        }
        return SmartMeter.builder()
                .meterNumber(meterNumber)
                .zoneId(zoneId)
                .houseId(houseId)
                .userId(userId)
                .build();
    }
}
