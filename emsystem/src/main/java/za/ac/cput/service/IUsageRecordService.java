package za.ac.cput.service;

import za.ac.cput.domain.UsageRecord;

import java.util.List;

public interface IUsageRecordService extends IService<UsageRecord, Integer> {

    UsageRecord create(UsageRecord usageRecord);

    UsageRecord update(Integer usageId, UsageRecord usageRecord);

    List<UsageRecord> getAll();
}
