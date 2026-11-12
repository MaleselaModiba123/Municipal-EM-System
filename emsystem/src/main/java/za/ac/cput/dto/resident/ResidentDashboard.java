package za.ac.cput.dto.resident;

import java.util.List;
import za.ac.cput.domain.Alert;
import za.ac.cput.domain.MeterReading;
import za.ac.cput.domain.SmartMeter;
import za.ac.cput.domain.UsageRecord;

public record ResidentDashboard(
    SmartMeter meter,
    List<MeterRequestView> meterRequests,
    List<UsageRecord> records,
    List<MeterReading> readings,
    double totalKwh,
    double averageDailyKwh,
    List<Alert> alerts,
    long activeAlerts,
    long weeklyAlerts) {}
