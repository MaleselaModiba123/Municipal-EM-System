package za.ac.cput.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.domain.Zone;
import za.ac.cput.service.ZoneService;

import java.util.List;

@RestController
@RequestMapping("/zones")
public class ZoneController {

    private final ZoneService zoneService;

    @Autowired
    public ZoneController(ZoneService zoneService) {
        this.zoneService = zoneService;
    }

    @PostMapping("/create")
    public Zone create(@Valid @RequestBody Zone zone) {
        return zoneService.create(zone);
    }

    @GetMapping("/read/{zoneId}")
    public Zone read(@PathVariable Integer zoneId) {
        return zoneService.read(zoneId);
    }

    @PutMapping("/update/{zoneId}")
    public Zone update(@PathVariable Integer zoneId, @Valid @RequestBody Zone zone) {
        return zoneService.update(zoneId, zone);
    }

    @DeleteMapping("/delete/{zoneId}")
    public void delete(@PathVariable Integer zoneId) {
        zoneService.delete(zoneId);
    }

    @GetMapping("/getAll")
    public List<Zone> getAll() {
        return zoneService.getAll();
    }

    @GetMapping("/district/{district}")
    public List<Zone> findByDistrict(@PathVariable String district) {
        return zoneService.findByDistrict(district);
    }

    @GetMapping("/area/{area}")
    public List<Zone> findByArea(@PathVariable String area) {
        return zoneService.findByArea(area);
    }
}
