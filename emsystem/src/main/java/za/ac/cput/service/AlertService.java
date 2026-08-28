package za.ac.cput.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.domain.Alert;
import za.ac.cput.repository.AlertRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertService implements IAlertService {

    private final AlertRepository alertRepository;

    @Autowired
    AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @Override
    public Alert create(Alert alert) {
        return alertRepository.save(alert);
    }

    @Override
    public Alert read(Integer alertId) {
        return alertRepository.findById(alertId).orElse(null);
    }

    @Override
    public Alert update(Integer alertId, Alert alert) {
        Alert existing = read(alertId);
        if (existing == null) {
            return null;
        }
        existing.setType(alert.getType());
        existing.setMessage(alert.getMessage());
        return alertRepository.save(existing);
    }

    @Override
    public void delete(Integer alertId) {
        alertRepository.deleteById(alertId);
    }

    @Override
    public List<Alert> getAll() {
        return alertRepository.findAllByOrderByTimestampDesc();
    }

    public List<Alert> findByType(String type) {
        return alertRepository.findByType(type);
    }

    // Alerts raised in the last seven days — the "This Week" figure on the dashboard
    public List<Alert> findRecent() {
        return alertRepository.findByTimestampAfter(LocalDateTime.now().minusDays(7));
    }

    /*
     * NOTE: Alert has no userId field, so alerts cannot yet be filtered per user.
     * The UML defines fetchAlerts(userID): Alert[], which needs a userId column on
     * Alert before a findByUser method can be added here.
     */
}
