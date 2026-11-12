package za.ac.cput.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.domain.User;
import za.ac.cput.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final AuthController auth;

    @Autowired
    public UserController(UserService userService, AuthController auth) {
        this.userService = userService;
        this.auth = auth;
    }

    @PostMapping("/create")
    public User create(@Valid @RequestBody User user) {
        return userService.create(user);
    }

    /*
     * Registration from the app: creates the account and requests approval for the meter
     * whose number the user entered, e.g. POST /users/register?meterNumber=CT-0001234
     */
    @PostMapping("/register")
    public User register(@Valid @RequestBody User user, @RequestParam String meterNumber, jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) {
        User created = userService.registerWithMeter(user, meterNumber);
        auth.signIn(created, request, response);
        return created;
    }

    @GetMapping("/read/{userId}")
    public User read(@PathVariable String userId) {
        return userService.read(userId);
    }

    @PutMapping("/update/{userId}")
    public User update(@PathVariable String userId, @RequestBody User user) {
        return userService.update(userId, user);
    }

    @DeleteMapping("/delete/{userId}")
    public void delete(@PathVariable String userId) {
        userService.delete(userId);
    }

    @GetMapping("/getAll")
    public List<User> getAll() {
        return userService.getAll();
    }

    /*
     * Login. The request body only needs userId and password, so it is not
     * validated as a full User (name and email are not supplied at login).
     * Returns 200 with the user on success, or 401 when the credentials fail.
     */
    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody User credentials, jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) {
        User user = userService.authenticate(credentials.getUserId(), credentials.getPassword());
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        auth.signIn(user, request, response);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/email/{email}")
    public User findByEmail(@PathVariable String email) {
        var result = userService.findByEmail(email);
        if (result == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Resource not found.");
        return result;
    }

    @GetMapping("/zone/{zoneId}")
    public List<User> findByZone(@PathVariable int zoneId) {
        return userService.findByZone(zoneId);
    }
}
