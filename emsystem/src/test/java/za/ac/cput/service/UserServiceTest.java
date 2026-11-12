package za.ac.cput.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import za.ac.cput.domain.User;
import za.ac.cput.factory.AddressFactory;
import za.ac.cput.factory.UserFactory;
import za.ac.cput.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@org.springframework.transaction.annotation.Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired private za.ac.cput.repository.ZoneRepository zones;
    private int zoneId;
    @org.junit.jupiter.api.BeforeEach void area() { zoneId = zones.save(new za.ac.cput.domain.Zone("Test", "Test")).getZoneId(); }

    private User newUser(String userId, String email) {
        return UserFactory.buildUser(userId, "Thabo Modiba", email, "Password123", zoneId,
                AddressFactory.buildAddress("12", "Long Street", "Bellville", "Cape Town", "7530"));
    }

    @Test
    void createHashesThePassword() {
        String id = "9001015800081";
        userRepository.deleteById(id);

        User created = userService.create(newUser(id, "hash@test.com"));
        assertNotNull(created);
        // The stored value must not be the plain-text password
        assertNotEquals("Password123", created.getPassword());

        userRepository.deleteById(id);
    }

    @Test
    void authenticateSucceedsWithCorrectPassword() {
        String id = "9001015800082";
        userRepository.deleteById(id);
        userService.create(newUser(id, "auth@test.com"));

        assertNotNull(userService.authenticate(id, "Password123"));
        assertNull(userService.authenticate(id, "WrongPassword1"));
        assertNull(userService.authenticate("0000000000000", "Password123"));

        userRepository.deleteById(id);
    }

    @Test
    void createRejectsDuplicateUserId() {
        String id = "9001015800083";
        userRepository.deleteById(id);
        userService.create(newUser(id, "dup@test.com"));

        assertThrows(IllegalStateException.class,
                () -> userService.create(newUser(id, "different@test.com")));

        userRepository.deleteById(id);
    }

    @Test
    void readAndDelete() {
        String id = "9001015800084";
        userRepository.deleteById(id);
        userService.create(newUser(id, "readdel@test.com"));

        assertEquals("Thabo Modiba", userService.read(id).getName());
        userService.delete(id);
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> userService.read(id));
    }
}
