-- Preserve area attribution when a meter later moves to another area.
ALTER TABLE usage_records ADD COLUMN zone_id INTEGER;
UPDATE usage_records SET zone_id = (SELECT zone_id FROM smart_meters WHERE smart_meters.meter_id = usage_records.meter_id);
ALTER TABLE usage_records MODIFY COLUMN zone_id INTEGER NOT NULL;
ALTER TABLE usage_records ADD CONSTRAINT fk_usage_zone FOREIGN KEY(zone_id) REFERENCES zones(zone_id);
ALTER TABLE smart_meters ADD COLUMN status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE';
ALTER TABLE alerts ADD COLUMN version BIGINT DEFAULT 0;
ALTER TABLE alerts ADD COLUMN resolved BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE alerts ADD COLUMN resolved_at TIMESTAMP(6);
ALTER TABLE alerts ADD COLUMN resolved_by VARCHAR(255);
ALTER TABLE alerts ADD COLUMN resolution_note VARCHAR(1000);
CREATE TABLE meter_link_requests (
 request_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 user_id VARCHAR(13) NOT NULL,
 meter_id INTEGER NOT NULL,
 status VARCHAR(32) NOT NULL,
 requested_at TIMESTAMP(6) NOT NULL,
 reviewed_at TIMESTAMP(6),
 reviewed_by VARCHAR(255),
 review_note VARCHAR(1000),
 pending_user_id VARCHAR(13) UNIQUE,
 pending_meter_id INTEGER UNIQUE,
 version BIGINT DEFAULT 0,
 CONSTRAINT fk_request_user FOREIGN KEY(user_id) REFERENCES users(user_id),
 CONSTRAINT fk_request_meter FOREIGN KEY(meter_id) REFERENCES smart_meters(meter_id)
);
CREATE INDEX idx_request_status_time ON meter_link_requests(status, requested_at);
CREATE TABLE audit_events (
 event_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 actor VARCHAR(255) NOT NULL,
 action VARCHAR(100) NOT NULL,
 resource_type VARCHAR(100) NOT NULL,
 resource_id VARCHAR(255) NOT NULL,
 detail VARCHAR(1000) NOT NULL,
 occurred_at TIMESTAMP(6) NOT NULL
);
CREATE INDEX idx_audit_time ON audit_events(occurred_at);
CREATE INDEX idx_audit_action ON audit_events(action);
