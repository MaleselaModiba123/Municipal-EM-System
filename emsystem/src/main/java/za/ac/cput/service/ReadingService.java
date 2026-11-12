package za.ac.cput.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import za.ac.cput.domain.Alert;
import za.ac.cput.domain.DateRange;
import za.ac.cput.domain.MeterReading;
import za.ac.cput.domain.MeterStatus;
import za.ac.cput.domain.SmartMeter;
import za.ac.cput.domain.UsageRecord;
import za.ac.cput.repository.AlertRepository;
import za.ac.cput.repository.MeterReadingRepository;
import za.ac.cput.repository.SmartMeterRepository;
import za.ac.cput.repository.UsageRecordRepository;

@Service
public class ReadingService {
    private static final ZoneId MUNICIPAL_ZONE = ZoneId.of("Africa/Johannesburg");

    private final SmartMeterRepository meters;
    private final MeterReadingRepository readings;
    private final UsageRecordRepository usage;
    private final AlertRepository alerts;
    private final double threshold;
    private final AuditService audit;

    public ReadingService(
            SmartMeterRepository meters,
            MeterReadingRepository readings,
            UsageRecordRepository usage,
            AlertRepository alerts,
            @Value("${app.alert.daily-kwh-threshold:30}") double threshold,
            AuditService audit) {
        if (!Double.isFinite(threshold) || threshold <= 0) {
            throw new IllegalArgumentException("Daily alert threshold must be finite and positive.");
        }
        this.meters = meters;
        this.readings = readings;
        this.usage = usage;
        this.alerts = alerts;
        this.threshold = threshold;
        this.audit = audit;
    }

    @Transactional
    public SmartMeter record(int meterId, double kwh, LocalDateTime at) {
        validateReading(kwh, at);
        SmartMeter meter = meters.lockById(meterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Meter not found."));
        if (meter.getStatus() != MeterStatus.ACTIVE) {
            throw new IllegalStateException("Only active meters accept readings.");
        }

        readings.findFirstByMeterIdOrderByRecordedAtDesc(meterId).ifPresent(previous -> {
            validateSequence(previous, kwh, at);
            // Reassignment starts a baseline, including when a previous owner returns.
            if (sameAssignment(meter, previous)) {
                recordConsumption(meter, previous, kwh, at);
            }
        });

        saveReading(meter, kwh, at);
        meter.setLastReadingKwh(kwh);
        meter.setLastReadingAt(at);
        SmartMeter saved = meters.save(meter);
        audit.record("READING_RECORDED", "METER", meterId,
                "Cumulative reading " + kwh + " kWh at " + at);
        return saved;
    }

    private void validateReading(double kwh, LocalDateTime at) {
        if (!Double.isFinite(kwh) || kwh < 0) {
            throw new IllegalArgumentException("Reading must be finite and nonnegative.");
        }
        if (at == null || at.isAfter(LocalDateTime.now(MUNICIPAL_ZONE).plusMinutes(1))) {
            throw new IllegalArgumentException("Reading time is required and cannot be in the future.");
        }
    }

    private void validateSequence(MeterReading previous, double kwh, LocalDateTime at) {
        if (!at.toLocalDate().isAfter(previous.getReadingDate())) {
            throw new IllegalStateException(
                    "Submit at most one reading per day, in chronological order.");
        }
        if (kwh < previous.getCumulativeKwh()) {
            throw new IllegalArgumentException(
                    "Cumulative reading cannot decrease. Meter resets require administrative reconciliation.");
        }
    }

    private boolean sameAssignment(SmartMeter meter, MeterReading previous) {
        return meter.isAssigned()
                && meter.getUserId().equals(previous.getUserId())
                && meter.getAssignmentVersion() == previous.getAssignmentVersion();
    }

    private void recordConsumption(
            SmartMeter meter, MeterReading previous, double kwh, LocalDateTime at) {
        double consumed = kwh - previous.getCumulativeKwh();
        DateRange period = new DateRange(previous.getReadingDate().plusDays(1), at.toLocalDate());
        boolean overlaps = usage.findByMeterId(meter.getMeterId()).stream()
                .anyMatch(record -> !record.getPeriod().getEndDate().isBefore(period.getStartDate())
                        && !record.getPeriod().getStartDate().isAfter(period.getEndDate()));
        if (overlaps) {
            throw new IllegalStateException(
                    "Reading interval overlaps existing consumption. Reconcile it before ingestion.");
        }

        UsageRecord interval = new UsageRecord(
                meter.getUserId(), meter.getMeterId(), period, consumed);
        interval.setZoneId(meter.getZoneId());
        usage.save(interval);

        double daily = consumed / ChronoUnit.DAYS.between(previous.getReadingDate(), at.toLocalDate());
        if (daily > threshold) {
            Alert alert = new Alert("HIGH_USAGE", String.format(Locale.ROOT,
                    "Average use of %.2f kWh/day exceeds your %.2f kWh/day threshold for %s to %s.",
                    daily, threshold, period.getStartDate(), period.getEndDate()));
            alert.setUserId(meter.getUserId());
            alert.setMeterId(meter.getMeterId());
            alerts.save(alert);
        }
    }

    private void saveReading(SmartMeter meter, double kwh, LocalDateTime at) {
        MeterReading reading = new MeterReading();
        reading.setAssignmentVersion(meter.getAssignmentVersion());
        reading.setMeterId(meter.getMeterId());
        reading.setUserId(meter.getUserId());
        reading.setCumulativeKwh(kwh);
        reading.setRecordedAt(at);
        reading.setReadingDate(at.toLocalDate());
        readings.save(reading);
    }
}
