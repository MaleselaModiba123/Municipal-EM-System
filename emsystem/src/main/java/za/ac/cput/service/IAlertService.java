package za.ac.cput.service;

import za.ac.cput.domain.Alert;

import java.util.List;

public interface IAlertService extends IService<Alert, Integer> {

    Alert create(Alert alert);

    Alert update(Integer alertId, Alert alert);

    List<Alert> getAll();
}
