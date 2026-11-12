package za.ac.cput.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import za.ac.cput.domain.Alert;
import za.ac.cput.domain.User;
import za.ac.cput.dto.resident.MeterClaimRequest;
import za.ac.cput.dto.resident.MeterRequestView;
import za.ac.cput.dto.resident.ProfileRequest;
import za.ac.cput.dto.resident.ResidentDashboard;
import za.ac.cput.service.ResidentService;

@RestController
@RequestMapping({"/resident", "/api/resident"})
public class ResidentController {
    private final ResidentService residents;

    public ResidentController(ResidentService residents) {
        this.residents = residents;
    }

    @GetMapping("/dashboard")
    public ResidentDashboard dashboard(Authentication auth,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return residents.dashboard(auth.getName(), startDate, endDate);
    }

    @PostMapping("/alerts/{id}/acknowledge")
    public Alert acknowledge(Authentication auth, @PathVariable Integer id) {
        return residents.acknowledge(auth.getName(), id);
    }

    @PutMapping("/profile")
    public User profile(Authentication auth, @Valid @RequestBody ProfileRequest profile) {
        return residents.updateProfile(auth.getName(), profile);
    }

    @PostMapping("/meter")
    public MeterRequestView claim(Authentication auth, @Valid @RequestBody MeterClaimRequest claim) {
        return residents.claimMeter(auth.getName(), claim.meterNumber());
    }

    @GetMapping("/meter-requests")
    public List<MeterRequestView> requests(Authentication auth) {
        return residents.requests(auth.getName());
    }
}
