package za.ac.cput.controller;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.domain.SmartMeter;
import za.ac.cput.service.ReadingService;
import java.time.LocalDateTime;
@RestController
@RequestMapping("/admin/readings")
public class ReadingController {
    private final ReadingService readings;
    public ReadingController(ReadingService readings) { this.readings = readings; }
    public record Submission(@Positive int meterId, @PositiveOrZero double cumulativeKwh, @NotNull LocalDateTime recordedAt) {}
    @PostMapping
    public SmartMeter submit(@Valid @RequestBody Submission body) {
        return readings.record(body.meterId(), body.cumulativeKwh(), body.recordedAt());
    }
}
