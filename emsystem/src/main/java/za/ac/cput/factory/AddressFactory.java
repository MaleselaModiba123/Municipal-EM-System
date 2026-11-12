package za.ac.cput.factory;

import za.ac.cput.domain.Address;
import za.ac.cput.util.Helper;

public class AddressFactory {
    public static Address buildAddress(String streetNumber, String streetName,
                                       String suburb, String city, String postalCode) {
        if (
                Helper.isNullOrEmpty(streetNumber) ||
                        Helper.isNullOrEmpty(streetName) ||
                        Helper.isNullOrEmpty(suburb) ||
                        Helper.isNullOrEmpty(city) ||
                        !Helper.isValidPostalCode(postalCode)
        ) {
            return null;
        }
        return Address.builder()
                .streetNumber(streetNumber)
                .streetName(streetName)
                .suburb(suburb)
                .city(city)
                .postalCode(postalCode)
                .build();
    }
}
