package za.ac.cput.factory;

import za.ac.cput.domain.Alert;
import za.ac.cput.util.Helper;

public class AlertFactory {
    public static Alert buildAlert(String type, String message) {
        if (
                Helper.isNullOrEmpty(type) ||
                        Helper.isNullOrEmpty(message)
        ) {
            return null;
        }
        return Alert.builder()
                .type(type)
                .message(message)
                .build();
    }
}
