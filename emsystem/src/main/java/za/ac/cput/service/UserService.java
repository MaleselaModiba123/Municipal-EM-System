package za.ac.cput.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.domain.SmartMeter;
import za.ac.cput.domain.User;
import za.ac.cput.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService implements IUserService {

    private final UserRepository userRepository;
    private final MeterLinkService meterLinks;
    private final AuditService audit;
    private final za.ac.cput.repository.SmartMeterRepository meters;
    private final za.ac.cput.repository.ZoneRepository zones;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    @Autowired
    UserService(UserRepository userRepository, MeterLinkService meterLinks, AuditService audit, za.ac.cput.repository.SmartMeterRepository meters, za.ac.cput.repository.ZoneRepository zones) {
        this.userRepository = userRepository;
        this.meterLinks = meterLinks; this.audit = audit;
        this.meters = meters; this.zones = zones;
    }

    @Override
    @Transactional
    public User create(User user) {
        if (user.getEmail() == null) throw new IllegalArgumentException("Email is required.");
        user.setEmail(user.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
        if (userRepository.existsByUserId(user.getUserId())) {
            throw new IllegalStateException("A user with this ID is already registered.");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalStateException("This email address is already registered.");
        }
        if (!zones.existsById(user.getZoneId())) throw new IllegalArgumentException("Area does not exist.");
        if (!za.ac.cput.util.Helper.isValidUserId(user.getUserId()) || !za.ac.cput.util.Helper.isValidPassword(user.getPassword()))
            throw new IllegalArgumentException("A 13-digit user ID and a password of at least eight characters containing a letter and number are required.");
        user.setEmail(user.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
        user.setRole("RESIDENT");
        user.setRegisteredAt(null); user.setLastLoginAt(null); user.setVersion(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User saved = userRepository.saveAndFlush(user);
        audit.record("USER_CREATED", "USER", saved.getUserId(), "Resident account created.");
        return saved;
    }

    @Transactional
    public User registerWithMeter(User user, String meterNumber) {
        SmartMeter meter = meters.lockByMeterNumber(meterNumber.trim().toUpperCase(java.util.Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("Meter number is not provisioned. Contact the municipality."));
        if (meter.isAssigned()) throw new IllegalStateException("This meter is already assigned.");
        if (!zones.existsById(user.getZoneId()) || meter.getZoneId() != user.getZoneId())
            throw new IllegalArgumentException("The selected area must match the meter area.");
        if (user.getAddress() == null) throw new IllegalArgumentException("An address is required.");
        User created = create(user);
        meterLinks.submit(created.getUserId(), meter.getMeterNumber());

        return created;
    }

    @Override
    public User read(String userId) {
        return userRepository.findById(userId).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "User not found."));
    }

    @Override
    @Transactional
    public User update(String userId, User user) {
        User existing = read(userId);
        if (user.getName() == null || user.getName().isBlank() || !za.ac.cput.util.Helper.isValidEmail(user.getEmail()))
            throw new IllegalArgumentException("A name and valid email are required.");
        var emailOwner = userRepository.findByEmail(user.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
        if (emailOwner.isPresent() && !emailOwner.get().getUserId().equals(userId)) throw new IllegalStateException("Email already registered.");
        existing.setName(user.getName());
        existing.setEmail(user.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
        if (!zones.existsById(user.getZoneId())) throw new IllegalArgumentException("Area does not exist.");
        if (meters.existsByUserId(userId) && existing.getZoneId() != user.getZoneId()) throw new IllegalStateException("Release the meter before changing area.");
        existing.setZoneId(user.getZoneId());

        String newPassword = user.getPassword();
        if (newPassword != null && !newPassword.isBlank()
                && !passwordEncoder.matches(newPassword, existing.getPassword())) {
            if (!za.ac.cput.util.Helper.isValidPassword(newPassword)) throw new IllegalArgumentException("Password must contain a letter and number and at least eight characters.");
            existing.setPassword(passwordEncoder.encode(newPassword));
        }
        User saved = userRepository.save(existing);
        audit.record("PROFILE_UPDATED", "USER", userId, "Profile updated; credentials and contact details omitted from audit.");
        return saved;
    }

    @Override
    @Transactional
    public void delete(String userId) {
        read(userId);
        if (meters.existsByUserId(userId)) throw new IllegalStateException("Release the user meter before deleting the account.");
        userRepository.deleteById(userId);
        audit.record("USER_DELETED", "USER", userId, "Unreferenced account deleted.");
    }

    @Override
    public List<User> getAll() {
        return userRepository.findAll();
    }

    public User authenticate(String userId, String rawPassword) {
        User user = userId == null ? null : userRepository.findById(userId).orElse(null);
        if (user == null || rawPassword == null || !passwordEncoder.matches(rawPassword, user.getPassword())) {
            return null;
        }
        user.setLastLoginAt(LocalDateTime.now(java.time.ZoneId.of("Africa/Johannesburg")));
        return userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public List<User> findByZone(int zoneId) {
        return userRepository.findByZoneId(zoneId);
    }
}
