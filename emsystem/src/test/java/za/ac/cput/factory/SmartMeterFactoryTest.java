package za.ac.cput.factory;

import org.junit.jupiter.api.Test;
import za.ac.cput.domain.SmartMeter;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class SmartMeterFactoryTest {

    @Test
    void buildSmartMeter() {
        SmartMeter smartMeter = SmartMeterFactory.buildSmartMeter("CT-0001234", 5, "HSE-00123");
        assertNotNull(smartMeter);
        System.out.println(smartMeter.toString());
    }

    @Test
    void buildSmartMeterWithFail() {
        SmartMeter smartMeter = SmartMeterFactory.buildSmartMeter("", -1, "");
        assertNull(smartMeter);
    }
}
