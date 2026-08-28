package za.ac.cput.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import za.ac.cput.domain.User;
import za.ac.cput.factory.UserFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User saveUser() {
        User user = UserFactory.buildUser("9001015800081", "Thabo Modiba",
                "thabo@gmail.com", "Password123", 5);
        return userRepository.save(user);
    }

    @Test
    void findByUserIdAndPassword() {
        saveUser();
        assertTrue(userRepository
                .findByUserIdAndPassword("9001015800081", "Password123").isPresent());
        // Wrong password must not match
        assertFalse(userRepository
                .findByUserIdAndPassword("9001015800081", "WrongPass1").isPresent());
    }

    @Test
    void findByEmail() {
        saveUser();
        assertTrue(userRepository.findByEmail("thabo@gmail.com").isPresent());
    }

    @Test
    void findByZoneId() {
        saveUser();
        assertEquals(1, userRepository.findByZoneId(5).size());
    }

    @Test
    void existsChecks() {
        saveUser();
        assertTrue(userRepository.existsByUserId("9001015800081"));
        assertTrue(userRepository.existsByEmail("thabo@gmail.com"));
        assertFalse(userRepository.existsByUserId("0000000000000"));
    }
}
