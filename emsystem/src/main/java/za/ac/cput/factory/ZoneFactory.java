package za.ac.cput.factory;

import za.ac.cput.domain.Zone;
import za.ac.cput.util.Helper;

public class ZoneFactory {
    public static Zone buildZone(String district, String area) {
        if (
                Helper.isNullOrEmpty(district) ||
                        Helper.isNullOrEmpty(area)
        ) {
            return null;
        }
        return Zone.builder()
                .district(district)
                .area(area)
                .build();
    }
}
