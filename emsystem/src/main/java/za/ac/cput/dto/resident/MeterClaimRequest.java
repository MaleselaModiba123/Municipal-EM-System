package za.ac.cput.dto.resident;

import jakarta.validation.constraints.NotBlank;

public record MeterClaimRequest(@NotBlank String meterNumber) {}
