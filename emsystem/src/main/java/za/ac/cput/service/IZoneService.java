package za.ac.cput.service;

import za.ac.cput.domain.Zone;

import java.util.List;

public interface IZoneService extends IService<Zone, Integer> {

    Zone create(Zone zone);

    Zone update(Integer zoneId, Zone zone);

    List<Zone> getAll();
}
