package za.ac.cput.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.domain.SmartMeter;
import za.ac.cput.repository.SmartMeterRepository;
import za.ac.cput.repository.ZoneRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Explicit development inventory, kept out of schema migrations and normal startup. */
@Service
public class MeterSeedService {
    private final SmartMeterRepository meters;
    private final ZoneRepository zones;
    private final SmartMeterService meterService;

    public MeterSeedService(SmartMeterRepository meters, ZoneRepository zones, SmartMeterService meterService) {
        this.meters = meters;
        this.zones = zones;
        this.meterService = meterService;
    }

    @Transactional
    public List<SmartMeter> seed(int zoneId) {
        if (zoneId <= 0 || !zones.existsById(zoneId)) {
            throw new IllegalArgumentException("Set METER_SEED_ZONE_ID to an existing municipal area ID.");
        }
        List<SmartMeter> inventory = new ArrayList<>();
        for (int number = 1001; number <= 1005; number++) {
            String suffix = String.format(Locale.ROOT, "%07d", number);
            String meterNumber = "CT-" + suffix;
            SmartMeter existing = meters.findByMeterNumber(meterNumber).orElse(null);
            if (existing != null) {
                // Never reset an owner, area, property or reading on a repeated seed.
                inventory.add(existing);
                continue;
            }
            inventory.add(meterService.create(new SmartMeter(
                    meterNumber, zoneId, "DEV-PROPERTY-" + suffix, null)));
        }
        return inventory;
    }
}
