package za.ac.cput.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.domain.UsageRecord;
import za.ac.cput.service.UsageRecordService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/usage")
public class UsageRecordController {

    private final UsageRecordService usageRecordService;

    @Autowired
    public UsageRecordController(UsageRecordService usageRecordService) {
        this.usageRecordService = usageRecordService;
    }

    @PostMapping("/create")
    public UsageRecord create(@Valid @RequestBody UsageRecord usageRecord) {
        return usageRecordService.create(usageRecord);
    }

    @GetMapping("/read/{usageId}")
    public UsageRecord read(@PathVariable Integer usageId) {
        return usageRecordService.read(usageId);
    }

    @PutMapping("/update/{usageId}")
    public UsageRecord update(@PathVariable Integer usageId, @Valid @RequestBody UsageRecord usageRecord) {
        return usageRecordService.update(usageId, usageRecord);
    }

    @DeleteMapping("/delete/{usageId}")
    public void delete(@PathVariable Integer usageId) {
        usageRecordService.delete(usageId);
    }

    @GetMapping("/getAll")
    public List<UsageRecord> getAll() {
        return usageRecordService.getAll();
    }

    @GetMapping("/user/{userId}")
    public List<UsageRecord> findByUser(@PathVariable String userId) {
        return usageRecordService.findByUser(userId);
    }

    @GetMapping("/meter/{meterId}")
    public List<UsageRecord> findByMeter(@PathVariable int meterId) {
        return usageRecordService.findByMeter(meterId);
    }

    // e.g. GET /usage/user/1/period?startDate=2026-06-01&endDate=2026-06-30
    @GetMapping("/user/{userId}/period")
    public List<UsageRecord> findByUserForPeriod(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return usageRecordService.findByUserForPeriod(userId, startDate, endDate);
    }

    /* ---- Figures shown on the Usage screen ---- */

    @GetMapping("/user/{userId}/total")
    public double totalForUser(@PathVariable String userId) {
        return usageRecordService.totalUsageForUser(userId);
    }

    @GetMapping("/user/{userId}/average")
    public double averageDailyForUser(@PathVariable String userId) {
        return usageRecordService.averageDailyUsageForUser(userId);
    }

    @GetMapping("/user/{userId}/latest")
    public UsageRecord latestForUser(@PathVariable String userId) {
        return usageRecordService.latestForUser(userId);
    }
}
