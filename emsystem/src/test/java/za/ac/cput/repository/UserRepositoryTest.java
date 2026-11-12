package za.ac.cput.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import za.ac.cput.domain.Address;
import za.ac.cput.domain.User;
import za.ac.cput.factory.AddressFactory;
import za.ac.cput.factory.UserFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase(replace = org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired private za.ac.cput.repository.ZoneRepository zones;

    private User saveUser() {
        int zoneId = zones.save(new za.ac.cput.domain.Zone("Test", "Test")).getZoneId();
        User user = UserFactory.buildUser("9001015800081", "Thabo Modiba",
                "thabo@gmail.com", "Password123", zoneId,
                AddressFactory.buildAddress("12", "Long Street", "Bellville", "Cape Town", "7530"));
        return userRepository.save(user);
    }

    @Test
    void findByUserId() {
        saveUser();
        assertTrue(userRepository.findById("9001015800081").isPresent());
        assertFalse(userRepository.findById("0000000000000").isPresent());
    }

    @Test
    void findByEmail() {
        saveUser();
        assertTrue(userRepository.findByEmail("thabo@gmail.com").isPresent());
    }

    @Test
    void findByZoneId() {
        saveUser();
        assertEquals(1, userRepository.findByZoneId(userRepository.findAll().getFirst().getZoneId()).size());
    }

    @Test
    void existsChecks() {
        saveUser();
        assertTrue(userRepository.existsByUserId("9001015800081"));
        assertTrue(userRepository.existsByEmail("thabo@gmail.com"));
        assertFalse(userRepository.existsByUserId("0000000000000"));
    }
}
