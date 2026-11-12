package za.ac.cput.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.domain.*;
import za.ac.cput.service.*;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/municipal")
public class MunicipalController {
    private final MunicipalService municipality;
    private final MeterLinkService links;
    public MunicipalController(MunicipalService municipality, MeterLinkService links) { this.municipality = municipality; this.links = links; }
    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(@RequestParam(required = false) LocalDate startDate, @RequestParam(required = false) LocalDate endDate) {
        return municipality.dashboard(startDate, endDate);
    }
    @GetMapping("/meters")
    public MunicipalService.PageResult<MunicipalService.MeterView> meters(
            @RequestParam(required = false) String q, @RequestParam(required = false) Integer zoneId,
            @RequestParam(required = false) MeterStatus status, @RequestParam(required = false) String assignment,
            @RequestParam(required = false) String readingState, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return municipality.inventory(q, zoneId, status, assignment, readingState, page, size);
    }
    @GetMapping("/meters/{id}") public MunicipalService.MeterDetail detail(@PathVariable Integer id) { return municipality.detail(id); }
    public record StatusChange(@NotNull MeterStatus status, @NotBlank @Size(max = 900) String reason) {}
    @PutMapping("/meters/{id}/status")
    public MunicipalService.MeterView status(@PathVariable Integer id, @Valid @RequestBody StatusChange change) {
        return municipality.status(id, change.status(), change.reason());
    }
    @GetMapping("/requests")
    public MunicipalService.PageResult<MunicipalService.RequestView> requests(@RequestParam(required = false) MeterLinkRequest.Status status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return municipality.requests(status, page, size);
    }
    public record Review(@NotBlank @Size(max = 1000) String note) {}
    @PostMapping("/requests/{id}/approve") public MunicipalService.RequestView approve(@PathVariable Long id, @Valid @RequestBody Review review) {
        return municipality.requestView(links.review(id, true, review.note()));
    }
    @PostMapping("/requests/{id}/reject") public MunicipalService.RequestView reject(@PathVariable Long id, @Valid @RequestBody Review review) {
        return municipality.requestView(links.review(id, false, review.note()));
    }
    @GetMapping("/audit")
    public MunicipalService.PageResult<AuditEvent> audit(@RequestParam(required = false) String action, @RequestParam(required = false) String actor,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return municipality.history(action, actor, page, size);
    }
    @PostMapping("/alerts/{id}/resolve") public Alert resolve(@PathVariable Integer id, @Valid @RequestBody Review review) {
        return municipality.resolve(id, review.note());
    }
}
