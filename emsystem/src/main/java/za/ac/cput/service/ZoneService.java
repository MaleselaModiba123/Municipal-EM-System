package za.ac.cput.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.domain.Zone;
import za.ac.cput.repository.ZoneRepository;

import java.util.List;

@Service
public class ZoneService implements IZoneService {

    private final ZoneRepository zoneRepository;
    private final AuditService audit;

    @Autowired
    ZoneService(ZoneRepository zoneRepository, AuditService audit) {
        this.zoneRepository = zoneRepository; this.audit = audit;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Zone create(Zone zone) {
        zone.setZoneId(0);
        Zone saved = zoneRepository.save(zone);
        audit.record("AREA_CREATED", "ZONE", saved.getZoneId(), "Municipal area provisioned.");
        return saved;
    }

    @Override
    public Zone read(Integer zoneId) {
        return zoneRepository.findById(zoneId).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Resource not found."));
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Zone update(Integer zoneId, Zone zone) {
        Zone existing = read(zoneId);
        existing.setDistrict(zone.getDistrict());
        existing.setArea(zone.getArea());
        Zone saved = zoneRepository.save(existing);
        audit.record("AREA_UPDATED", "ZONE", zoneId, "Municipal area updated.");
        return saved;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void delete(Integer zoneId) {
        read(zoneId);
        zoneRepository.deleteById(zoneId);
        audit.record("AREA_DELETED", "ZONE", zoneId, "Unreferenced area deleted.");
    }

    @Override
    public List<Zone> getAll() {
        return zoneRepository.findAll();
    }

    public List<Zone> findByDistrict(String district) {
        return zoneRepository.findByDistrict(district);
    }

    public List<Zone> findByArea(String area) {
        return zoneRepository.findByArea(area);
    }
}
