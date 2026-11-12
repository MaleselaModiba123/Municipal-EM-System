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
    private final za.ac.cput.repository.UserRepository users;
    private final AuditService audit;

    @Autowired
    AlertService(AlertRepository alertRepository, za.ac.cput.repository.UserRepository users, AuditService audit) {
        this.alertRepository = alertRepository; this.users = users; this.audit = audit;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Alert create(Alert alert) {
        if (alert.getUserId() == null || !users.existsById(alert.getUserId())) throw new IllegalArgumentException("An existing alert recipient is required.");
        alert.setAlertId(0); alert.setTimestamp(LocalDateTime.now(java.time.ZoneId.of("Africa/Johannesburg")));
        alert.setAcknowledged(false); alert.setAcknowledgedAt(null);
        alert.setResolved(false); alert.setResolvedAt(null); alert.setResolvedBy(null); alert.setResolutionNote(null);
        Alert saved = alertRepository.save(alert);
        audit.record("ALERT_CREATED", "ALERT", saved.getAlertId(), "Manual alert created for a resident.");
        return saved;
    }

    @Override
    public Alert read(Integer alertId) {
        return alertRepository.findById(alertId).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Resource not found."));
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Alert update(Integer alertId, Alert alert) {
        Alert existing = read(alertId);
        existing.setType(alert.getType());
        existing.setMessage(alert.getMessage());
        Alert saved = alertRepository.save(existing);
        audit.record("ALERT_UPDATED", "ALERT", alertId, "Manual alert content updated.");
        return saved;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void delete(Integer alertId) {
        read(alertId);
        alertRepository.deleteById(alertId);
        audit.record("ALERT_DELETED", "ALERT", alertId, "Alert deleted by administrator.");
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
        return alertRepository.findByTimestampAfter(LocalDateTime.now(java.time.ZoneId.of("Africa/Johannesburg")).minusDays(7));
    }


}
