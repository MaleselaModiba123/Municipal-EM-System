package za.ac.cput.factory;

import za.ac.cput.domain.SmartMeter;
import za.ac.cput.util.Helper;

public class SmartMeterFactory {
    public static SmartMeter buildSmartMeter(int zoneId, String houseId) {
        if (
                Helper.isIntNotValid(zoneId) ||
                        Helper.isNullOrEmpty(houseId)
        ) {
            return null;
        }
        return SmartMeter.builder()
                .zoneId(zoneId)
                .houseId(houseId)
                .build();
    }
}
