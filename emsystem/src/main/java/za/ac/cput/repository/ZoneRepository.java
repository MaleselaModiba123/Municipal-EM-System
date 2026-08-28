package za.ac.cput.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.ac.cput.domain.Zone;

import java.util.List;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, Integer> {

    List<Zone> findByDistrict(String district);

    List<Zone> findByArea(String area);

    List<Zone> findByDistrictAndArea(String district, String area);
}
