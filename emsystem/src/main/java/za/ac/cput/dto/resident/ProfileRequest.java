package za.ac.cput.dto.resident;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import za.ac.cput.domain.Address;

public record ProfileRequest(
    @NotBlank String name,
    @NotBlank @Email String email,
    @Valid @NotNull Address address,
    String password) {}
