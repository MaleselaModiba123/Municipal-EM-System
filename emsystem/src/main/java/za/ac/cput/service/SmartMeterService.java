package za.ac.cput.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.domain.SmartMeter;
import za.ac.cput.repository.SmartMeterRepository;

import java.util.List;

@Service
public class SmartMeterService implements ISmartMeterService {

    private final SmartMeterRepository smartMeterRepository;
    private final za.ac.cput.repository.UserRepository users;
    private final za.ac.cput.repository.MeterReadingRepository readings;
    private final za.ac.cput.repository.ZoneRepository zones;
    private final AuditService audit;

    @Autowired
    SmartMeterService(SmartMeterRepository smartMeterRepository, za.ac.cput.repository.UserRepository users, za.ac.cput.repository.MeterReadingRepository readings, za.ac.cput.repository.ZoneRepository zones, AuditService audit) {
        this.smartMeterRepository = smartMeterRepository;
        this.users = users; this.readings = readings; this.zones = zones; this.audit = audit;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public SmartMeter create(SmartMeter smartMeter) {
        if (!zones.existsById(smartMeter.getZoneId())) throw new IllegalArgumentException("Area does not exist.");
        if (smartMeter.isAssigned()) throw new IllegalArgumentException("Provision unassigned meters, then assign them explicitly.");
        smartMeter.setMeterNumber(smartMeter.getMeterNumber().trim().toUpperCase(java.util.Locale.ROOT));
        smartMeter.setMeterId(0); smartMeter.setRowVersion(null); smartMeter.setLastReadingAt(null); smartMeter.setLastReadingKwh(0); smartMeter.setAssignmentVersion(0); smartMeter.setStatus(za.ac.cput.domain.MeterStatus.INACTIVE);

        if (smartMeterRepository.existsByMeterNumber(smartMeter.getMeterNumber())) {
            throw new IllegalStateException("A meter with this meter number already exists.");
        }

        if (smartMeterRepository.existsByHouseId(smartMeter.getHouseId())) {
            throw new IllegalStateException("A meter is already registered for this house ID.");
        }
        SmartMeter saved = smartMeterRepository.save(smartMeter);
        audit.record("METER_PROVISIONED", "METER", saved.getMeterId(), "Meter " + saved.getMeterNumber() + " provisioned in area " + saved.getZoneId());
        return saved;
    }

    @Override
    public SmartMeter read(Integer meterId) {
        return smartMeterRepository.findById(meterId).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Resource not found."));
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public SmartMeter update(Integer meterId, SmartMeter smartMeter) {
        SmartMeter existing = read(meterId);
        if (!zones.existsById(smartMeter.getZoneId())) throw new IllegalArgumentException("Area does not exist.");
        if (existing.isAssigned() && existing.getZoneId() != smartMeter.getZoneId())
            throw new IllegalStateException("Release the meter before changing its area.");
        existing.setZoneId(smartMeter.getZoneId());
        existing.setHouseId(smartMeter.getHouseId());
        SmartMeter saved = smartMeterRepository.save(existing);
        audit.record("METER_UPDATED", "METER", meterId, "Meter property/area updated.");
        return saved;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void delete(Integer meterId) {
        SmartMeter meter = read(meterId);
        if (meter.isAssigned() || !readings.findByMeterIdOrderByRecordedAtDesc(meterId).isEmpty())
            throw new IllegalStateException("Assigned meters or meters with reading history cannot be deleted.");
        smartMeterRepository.deleteById(meterId);
        audit.record("METER_DELETED", "METER", meterId, "Unassigned meter without history deleted.");
    }

    @Override
    public List<SmartMeter> getAll() {
        return smartMeterRepository.findAll();
    }


    public SmartMeter findByMeterNumber(String meterNumber) {
        return smartMeterRepository.findByMeterNumber(meterNumber.trim().toUpperCase(java.util.Locale.ROOT)).orElse(null);
    }

    public SmartMeter findByHouseId(String houseId) {
        return smartMeterRepository.findByHouseId(houseId).orElse(null);
    }


    public SmartMeter findByUser(String userId) {
        return smartMeterRepository.findByUserId(userId).orElse(null);
    }

    public List<SmartMeter> findUnassigned() {
        return smartMeterRepository.findByUserIdIsNull();
    }

    /*
     * Assigns a meter to an account holder. A user may hold only one meter, and a
     * meter may belong to only one user, so both directions are checked before
     * the link is made.
     */
    @org.springframework.transaction.annotation.Transactional
    public SmartMeter assignToUser(Integer meterId, String userId) {
        SmartMeter meter = smartMeterRepository.lockById(meterId).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Meter not found."));
        if (meter.getStatus() == za.ac.cput.domain.MeterStatus.FAULTY || meter.getStatus() == za.ac.cput.domain.MeterStatus.RETIRED)
            throw new IllegalStateException("Faulty or retired meters cannot be assigned.");
        if (!users.existsById(userId)) throw new IllegalArgumentException("User does not exist.");
        if (!"RESIDENT".equals(users.findById(userId).orElseThrow().getRole())) throw new IllegalArgumentException("Only resident accounts can hold meters.");
        if (users.findById(userId).orElseThrow().getZoneId() != meter.getZoneId()) throw new IllegalArgumentException("Meter and user areas must match.");
        if (meter.isAssigned() && !meter.getUserId().equals(userId)) {
            throw new IllegalStateException("This meter is already assigned to another user.");
        }
        if (smartMeterRepository.existsByUserId(userId)
                && smartMeterRepository.findByUserId(userId).get().getMeterId() != meterId.intValue()) {
            throw new IllegalStateException("This user already has a meter assigned.");
        }
        boolean changed = !userId.equals(meter.getUserId());
        if (changed) meter.setAssignmentVersion(meter.getAssignmentVersion() + 1);
        meter.setUserId(userId);
        meter.setStatus(za.ac.cput.domain.MeterStatus.ACTIVE);
        SmartMeter saved = smartMeterRepository.save(meter);
        if (changed) audit.record("METER_ASSIGNED", "METER", meterId, "Assigned to resident " + userId);
        return saved;
    }

    @org.springframework.transaction.annotation.Transactional
    public SmartMeter unassign(Integer meterId) {
        SmartMeter meter = smartMeterRepository.lockById(meterId).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Meter not found."));
        boolean changed = meter.isAssigned();
        if (changed) meter.setAssignmentVersion(meter.getAssignmentVersion() + 1);
        meter.setUserId(null);
        if (meter.getStatus() == za.ac.cput.domain.MeterStatus.ACTIVE) meter.setStatus(za.ac.cput.domain.MeterStatus.INACTIVE);
        SmartMeter saved = smartMeterRepository.save(meter);
        if (changed) audit.record("METER_RELEASED", "METER", meterId, "Assignment released; available meter made INACTIVE; blocked status and history retained.");
        return saved;
    }

    public List<SmartMeter> findByZone(int zoneId) {
        return smartMeterRepository.findByZoneId(zoneId);
    }
}
