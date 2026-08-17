package za.ac.cput.factory;

import org.junit.jupiter.api.Test;
import za.ac.cput.domain.Alert;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class AlertFactoryTest {

    @Test
    void buildAlert() {
        Alert alert = AlertFactory.buildAlert("HIGH_USAGE",
                "Your usage is 30% higher than last month.");
        assertNotNull(alert);
        System.out.println(alert.toString());
    }

    @Test
    void buildAlertWithFail() {
        Alert alert = AlertFactory.buildAlert("", "Your usage is high.");
        assertNull(alert);
    }
}
