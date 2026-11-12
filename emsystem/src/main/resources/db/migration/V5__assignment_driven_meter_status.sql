-- Available meters become ACTIVE only when assigned. Preserve operational blocks.
UPDATE smart_meters SET status = 'INACTIVE' WHERE user_id IS NULL AND status = 'ACTIVE';
UPDATE smart_meters SET status = 'ACTIVE' WHERE user_id IS NOT NULL AND status = 'INACTIVE';
ALTER TABLE smart_meters ALTER COLUMN status SET DEFAULT 'INACTIVE';
ALTER TABLE smart_meters ADD CONSTRAINT chk_meter_assignment_status CHECK (
    (status = 'ACTIVE' AND user_id IS NOT NULL) OR
    (status = 'INACTIVE' AND user_id IS NULL) OR
    status IN ('FAULTY', 'RETIRED')
);
