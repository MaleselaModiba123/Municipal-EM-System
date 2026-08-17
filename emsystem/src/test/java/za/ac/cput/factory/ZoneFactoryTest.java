package za.ac.cput.factory;

import org.junit.jupiter.api.Test;
import za.ac.cput.domain.Zone;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class ZoneFactoryTest {

    @Test
    void buildZone() {
        Zone zone = ZoneFactory.buildZone("Cape Town", "Bellville");
        assertNotNull(zone);
        System.out.println(zone.toString());
    }

    @Test
    void buildZoneWithFail() {
        Zone zone = ZoneFactory.buildZone("", "Bellville");
        assertNull(zone);
    }
}
