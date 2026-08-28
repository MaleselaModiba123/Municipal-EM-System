package za.ac.cput.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import za.ac.cput.domain.User;
import za.ac.cput.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService implements IUserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    @Autowired
    UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /*
     * Registers a new user. The password is hashed before it is stored, so the
     * plain-text password never reaches the database.
     */
    @Override
    public User create(User user) {
        if (userRepository.existsByUserId(user.getUserId())) {
            throw new IllegalStateException("A user with this ID is already registered.");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalStateException("This email address is already registered.");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User read(String userId) {
        return userRepository.findById(userId).orElse(null);
    }

    @Override
    public User update(String userId, User user) {
        User existing = read(userId);
        if (existing == null) {
            return null;
        }
        existing.setName(user.getName());
        existing.setEmail(user.getEmail());
        existing.setZoneId(user.getZoneId());

        // Only re-hash when a genuinely new password was supplied
        String newPassword = user.getPassword();
        if (newPassword != null && !newPassword.isBlank()
                && !passwordEncoder.matches(newPassword, existing.getPassword())) {
            existing.setPassword(passwordEncoder.encode(newPassword));
        }
        return userRepository.save(existing);
    }

    @Override
    public void delete(String userId) {
        userRepository.deleteById(userId);
    }

    @Override
    public List<User> getAll() {
        return userRepository.findAll();
    }

    /*
     * Login. Returns the user on success, or null when the ID is unknown or the
     * password does not match. The stored password is a BCrypt hash, so it has to
     * be compared with matches() rather than looked up by value.
     */
    public User authenticate(String userId, String rawPassword) {
        User user = read(userId);
        if (user == null || !passwordEncoder.matches(rawPassword, user.getPassword())) {
            return null;
        }
        user.setLastLoginAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public List<User> findByZone(int zoneId) {
        return userRepository.findByZoneId(zoneId);
    }
}
