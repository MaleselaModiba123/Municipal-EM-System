package za.ac.cput.service;

import za.ac.cput.domain.SmartMeter;

import java.util.List;

public interface ISmartMeterService extends IService<SmartMeter, Integer> {

    SmartMeter create(SmartMeter smartMeter);

    SmartMeter update(Integer meterId, SmartMeter smartMeter);

    List<SmartMeter> getAll();
}
