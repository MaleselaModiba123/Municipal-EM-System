package za.ac.cput.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.domain.Zone;
import za.ac.cput.repository.ZoneRepository;

import java.util.List;

@Service
public class ZoneService implements IZoneService {

    private final ZoneRepository zoneRepository;

    @Autowired
    ZoneService(ZoneRepository zoneRepository) {
        this.zoneRepository = zoneRepository;
    }

    @Override
    public Zone create(Zone zone) {
        return zoneRepository.save(zone);
    }

    @Override
    public Zone read(Integer zoneId) {
        return zoneRepository.findById(zoneId).orElse(null);
    }

    @Override
    public Zone update(Integer zoneId, Zone zone) {
        Zone existing = read(zoneId);
        if (existing == null) {
            return null;
        }
        existing.setDistrict(zone.getDistrict());
        existing.setArea(zone.getArea());
        return zoneRepository.save(existing);
    }

    @Override
    public void delete(Integer zoneId) {
        zoneRepository.deleteById(zoneId);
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
