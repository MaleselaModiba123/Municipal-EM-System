package za.ac.cput.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.Valid;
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

    @Version
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long version;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Email
    @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    /*
     * WRITE_ONLY: the password can be sent in to the API (register, login) but is
     * never serialised back out, so the stored BCrypt hash is not exposed in
     * any REST response.
     */
    @NotBlank
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private int zoneId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(nullable = false)
    private String role = "RESIDENT";

    // The household address, stored inline as street_number, street_name, etc.
    @Embedded
    @Valid
    private Address address;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(updatable = false)
    private LocalDateTime registeredAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime lastLoginAt;

    @Builder
    public User(String userId, String name, String email, String password, int zoneId, Address address) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.zoneId = zoneId;
        this.address = address;
        this.registeredAt = LocalDateTime.now(java.time.ZoneId.of("Africa/Johannesburg"));
    }

    public void register() {
        if (this.registeredAt == null)
            this.registeredAt = LocalDateTime.now(java.time.ZoneId.of("Africa/Johannesburg"));
    }

    /*
     * Jackson builds an incoming request body with the no-arg constructor and
     * setters, so the builder constructor never runs for a user registered
     * through the REST API and registeredAt would be null.
     */
    @PrePersist
    protected void onCreate() {
        register();
    }

    public String viewProfile() {
        return "User{userId='" + userId + '\''
                + ", name='" + name + '\''
                + ", email='" + email + '\''
                + ", zoneId=" + zoneId + '}';
    }
}
