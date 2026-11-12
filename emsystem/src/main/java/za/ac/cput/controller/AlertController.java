package za.ac.cput.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.domain.Alert;
import za.ac.cput.service.AlertService;

import java.util.List;

@RestController
@RequestMapping("/alerts")
public class AlertController {

    private final AlertService alertService;

    @Autowired
    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @PostMapping("/create")
    public Alert create(@Valid @RequestBody Alert alert) {
        return alertService.create(alert);
    }

    @GetMapping("/read/{alertId}")
    public Alert read(@PathVariable Integer alertId) {
        return alertService.read(alertId);
    }

    @PutMapping("/update/{alertId}")
    public Alert update(@PathVariable Integer alertId, @Valid @RequestBody Alert alert) {
        return alertService.update(alertId, alert);
    }

    @DeleteMapping("/delete/{alertId}")
    public void delete(@PathVariable Integer alertId) {
        alertService.delete(alertId);
    }

    // Most recent first
    @GetMapping("/getAll")
    public List<Alert> getAll() {
        return alertService.getAll();
    }

    @GetMapping("/type/{type}")
    public List<Alert> findByType(@PathVariable String type) {
        return alertService.findByType(type);
    }

    // Alerts from the last seven days — the "This Week" figure on the dashboard
    @GetMapping("/recent")
    public List<Alert> findRecent() {
        return alertService.findRecent();
    }


}
