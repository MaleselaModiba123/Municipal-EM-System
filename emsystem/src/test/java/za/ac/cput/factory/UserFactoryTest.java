package za.ac.cput.factory;

import org.junit.jupiter.api.Test;
import za.ac.cput.domain.Address;
import za.ac.cput.domain.User;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserFactoryTest {

    private static final Address ADDRESS =
            AddressFactory.buildAddress("12", "Long Street", "Bellville", "Cape Town", "7530");

    @Test
    void buildUser() {
        User user = UserFactory.buildUser("9001015800081", "Thabo Modiba",
                "thabo@gmail.com", "Password123", 5, ADDRESS);
        assertNotNull(user);
        System.out.println(user.toString());
    }

    @Test
    void buildUserWithFail() {
        // User ID is not 13 digits
        User user = UserFactory.buildUser("12345", "Thabo Modiba",
                "thabo@gmail.com", "Password123", 5, ADDRESS);
        assertNull(user);
    }
}
