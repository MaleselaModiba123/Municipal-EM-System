-- READ ONLY: run against a backup/clone of the legacy schema before migration.
-- All orphan queries must return zero rows after reviewed data repair.
SELECT u.user_id, u.zone_id FROM users u LEFT JOIN zones z ON z.zone_id=u.zone_id WHERE z.zone_id IS NULL;
SELECT m.meter_id, m.zone_id FROM smart_meters m LEFT JOIN zones z ON z.zone_id=m.zone_id WHERE z.zone_id IS NULL;
SELECT m.meter_id, m.user_id FROM smart_meters m LEFT JOIN users u ON u.user_id=m.user_id WHERE m.user_id IS NOT NULL AND u.user_id IS NULL;
SELECT r.usage_id, r.user_id FROM usage_records r LEFT JOIN users u ON u.user_id=CAST(r.user_id AS CHAR) WHERE u.user_id IS NULL;
SELECT r.usage_id, r.meter_id FROM usage_records r LEFT JOIN smart_meters m ON m.meter_id=r.meter_id WHERE m.meter_id IS NULL;
SELECT user_id FROM users WHERE LENGTH(user_id)<>13 OR user_id REGEXP '[^0-9]';
SELECT usage_id FROM usage_records WHERE period_start IS NULL OR period_end IS NULL OR period_end<period_start OR usage_kwh<0;
SELECT UPPER(TRIM(meter_number)), COUNT(*) FROM smart_meters GROUP BY UPPER(TRIM(meter_number)) HAVING COUNT(*)>1;
SELECT LOWER(TRIM(email)), COUNT(*) FROM users GROUP BY LOWER(TRIM(email)) HAVING COUNT(*)>1;
SELECT a.usage_id, b.usage_id FROM usage_records a JOIN usage_records b ON a.meter_id=b.meter_id AND a.usage_id<b.usage_id AND a.period_start<=b.period_end AND a.period_end>=b.period_start;
