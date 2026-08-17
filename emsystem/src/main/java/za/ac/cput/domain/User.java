package za.ac.cput.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "password")
public class User {

    @Id
    @Pattern(regexp = "\\d{13}", message = "User ID must be exactly 13 digits.")
    @Column(updatable = false, nullable = false, length = 13)
    private String userId;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Email
    @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private int zoneId;

    @Column(updatable = false)
    private LocalDateTime registeredAt;

    private LocalDateTime lastLoginAt;

    @Builder
    public User(String userId, String name, String email, String password, int zoneId) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.zoneId = zoneId;
        this.registeredAt = LocalDateTime.now();
    }

    public void register() {
        if (this.registeredAt == null)
            this.registeredAt = LocalDateTime.now();
    }

    public boolean login(String userId, String password) {
        boolean success = this.userId.equals(userId)
                && this.password.equals(password);
        if (success)
            this.lastLoginAt = LocalDateTime.now();
        return success;
    }

    public String viewProfile() {
        return "User{userId='" + userId + '\''
                + ", name='" + name + '\''
                + ", email='" + email + '\''
                + ", zoneId=" + zoneId + '}';
    }
}
