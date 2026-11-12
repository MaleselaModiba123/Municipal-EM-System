package za.ac.cput.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.domain.SmartMeter;
import za.ac.cput.service.SmartMeterService;

import java.util.List;

@RestController
@RequestMapping("/meters")
public class SmartMeterController {

    private final SmartMeterService smartMeterService;
    private final za.ac.cput.service.ReadingService readings;

    @Autowired
    public SmartMeterController(SmartMeterService smartMeterService, za.ac.cput.service.ReadingService readings) {
        this.smartMeterService = smartMeterService; this.readings = readings;
    }

    @PostMapping("/create")
    public SmartMeter create(@Valid @RequestBody SmartMeter smartMeter) {
        return smartMeterService.create(smartMeter);
    }

    @GetMapping("/read/{meterId}")
    public SmartMeter read(@PathVariable Integer meterId) {
        return smartMeterService.read(meterId);
    }

    @PutMapping("/update/{meterId}")
    public SmartMeter update(@PathVariable Integer meterId, @Valid @RequestBody SmartMeter smartMeter) {
        return smartMeterService.update(meterId, smartMeter);
    }

    @DeleteMapping("/delete/{meterId}")
    public void delete(@PathVariable Integer meterId) {
        smartMeterService.delete(meterId);
    }

    @GetMapping("/getAll")
    public List<SmartMeter> getAll() {
        return smartMeterService.getAll();
    }

    @GetMapping("/number/{meterNumber}")
    public SmartMeter findByMeterNumber(@PathVariable String meterNumber) {
        var result = smartMeterService.findByMeterNumber(meterNumber);
        if (result == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Resource not found.");
        return result;
    }

    @GetMapping("/house/{houseId}")
    public SmartMeter findByHouseId(@PathVariable String houseId) {
        var result = smartMeterService.findByHouseId(houseId);
        if (result == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Resource not found.");
        return result;
    }

    @GetMapping("/zone/{zoneId}")
    public List<SmartMeter> findByZone(@PathVariable int zoneId) {
        return smartMeterService.findByZone(zoneId);
    }

    @PostMapping("/reading/{meterId}")
    public SmartMeter recordReading(@PathVariable Integer meterId, @RequestParam double kwh) {
        return readings.record(meterId, kwh, java.time.LocalDateTime.now(java.time.ZoneId.of("Africa/Johannesburg")));
    }

    @GetMapping("/user/{userId}")
    public SmartMeter findByUser(@PathVariable String userId) {
        var result = smartMeterService.findByUser(userId);
        if (result == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Resource not found.");
        return result;
    }

    @GetMapping("/unassigned")
    public List<SmartMeter> findUnassigned() {
        return smartMeterService.findUnassigned();
    }

    @PostMapping("/assign/{meterId}")
    public SmartMeter assignToUser(@PathVariable Integer meterId, @RequestParam String userId) {
        return smartMeterService.assignToUser(meterId, userId);
    }

    @PostMapping("/unassign/{meterId}")
    public SmartMeter unassign(@PathVariable Integer meterId) {
        return smartMeterService.unassign(meterId);
    }
}
