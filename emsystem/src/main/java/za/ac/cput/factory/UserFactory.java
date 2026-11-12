package za.ac.cput.factory;

import za.ac.cput.domain.Address;
import za.ac.cput.domain.User;
import za.ac.cput.util.Helper;

public class UserFactory {

    public static User buildUser(String userId, String name, String email, String password,
                                 int zoneId, Address address) {
        if (
                !Helper.isValidUserId(userId) ||
                        Helper.isNullOrEmpty(name) ||
                        !Helper.isValidEmail(email) ||
                        !Helper.isValidPassword(password) ||
                        Helper.isIntNotValid(zoneId) ||
                        address == null
        ) {
            return null;
        }
        return User.builder()
                .userId(userId)
                .name(name)
                .email(email)
                .password(password)
                .zoneId(zoneId)
                .address(address)
                .build();
    }
}
