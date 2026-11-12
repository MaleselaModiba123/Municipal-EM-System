package za.ac.cput.dto.resident;

import java.time.LocalDateTime;
import za.ac.cput.domain.MeterLinkRequest;

public record MeterRequestView(
    Long requestId,
    String meterNumber,
    MeterLinkRequest.Status status,
    LocalDateTime requestedAt,
    LocalDateTime reviewedAt,
    String reviewNote) {}
