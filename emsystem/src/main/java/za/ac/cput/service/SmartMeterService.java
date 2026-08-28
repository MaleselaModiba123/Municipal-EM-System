package za.ac.cput.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.domain.SmartMeter;
import za.ac.cput.repository.SmartMeterRepository;

import java.util.List;

@Service
public class SmartMeterService implements ISmartMeterService {

    private final SmartMeterRepository smartMeterRepository;

    @Autowired
    SmartMeterService(SmartMeterRepository smartMeterRepository) {
        this.smartMeterRepository = smartMeterRepository;
    }

    @Override
    public SmartMeter create(SmartMeter smartMeter) {
        // houseID is unique — one meter per household
        if (smartMeterRepository.existsByHouseId(smartMeter.getHouseId())) {
            throw new IllegalStateException("A meter is already registered for this house ID.");
        }
        return smartMeterRepository.save(smartMeter);
    }

    @Override
    public SmartMeter read(Integer meterId) {
        return smartMeterRepository.findById(meterId).orElse(null);
    }

    @Override
    public SmartMeter update(Integer meterId, SmartMeter smartMeter) {
        SmartMeter existing = read(meterId);
        if (existing == null) {
            return null;
        }
        existing.setZoneId(smartMeter.getZoneId());
        existing.setHouseId(smartMeter.getHouseId());
        return smartMeterRepository.save(existing);
    }

    @Override
    public void delete(Integer meterId) {
        smartMeterRepository.deleteById(meterId);
    }

    @Override
    public List<SmartMeter> getAll() {
        return smartMeterRepository.findAll();
    }

    public SmartMeter findByHouseId(String houseId) {
        return smartMeterRepository.findByHouseId(houseId).orElse(null);
    }

    public List<SmartMeter> findByZone(int zoneId) {
        return smartMeterRepository.findByZoneId(zoneId);
    }

    /*
     * Stores a new reading against the meter. Delegates the validation to the
     * domain object, which rejects negative readings.
     */
    public SmartMeter recordReading(Integer meterId, double kwh) {
        SmartMeter meter = read(meterId);
        if (meter == null) {
            return null;
        }
        meter.recordReading(kwh);
        return smartMeterRepository.save(meter);
    }
}
