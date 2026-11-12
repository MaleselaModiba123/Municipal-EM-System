ALTER TABLE users ADD COLUMN version BIGINT DEFAULT 0;
ALTER TABLE users ADD COLUMN role VARCHAR(255) NOT NULL DEFAULT 'RESIDENT';
ALTER TABLE usage_records MODIFY COLUMN user_id VARCHAR(13) NOT NULL;
ALTER TABLE alerts ADD COLUMN user_id VARCHAR(13);
ALTER TABLE alerts ADD COLUMN meter_id INTEGER;
ALTER TABLE alerts ADD COLUMN acknowledged BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE alerts ADD COLUMN acknowledged_at TIMESTAMP(6);
ALTER TABLE smart_meters ADD COLUMN row_version BIGINT DEFAULT 0;
ALTER TABLE smart_meters ADD COLUMN assignment_version INTEGER NOT NULL DEFAULT 0;
CREATE TABLE meter_readings (
 reading_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 meter_id INTEGER NOT NULL,
 user_id VARCHAR(13),
 assignment_version INTEGER NOT NULL DEFAULT 0,
 cumulative_kwh DOUBLE NOT NULL,
 recorded_at TIMESTAMP(6) NOT NULL,
 reading_date DATE NOT NULL,
 CONSTRAINT uk_meter_reading_day UNIQUE(meter_id, reading_date)
);
CREATE INDEX idx_usage_user_period ON usage_records(user_id, period_end);
CREATE INDEX idx_alert_user_time ON alerts(user_id, timestamp);
CREATE INDEX idx_reading_user_time ON meter_readings(user_id, recorded_at);
