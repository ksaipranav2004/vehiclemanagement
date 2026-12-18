-- Run this script on the WORKING vehicle_db from the previous updated ZIP.
-- Back up first and stop Tomcat. No columns or tables are deleted.
USE vehicle_db;

-- Some earlier installations have this check, others do not.
-- Temporarily remove it only if present, then expand the status enum.
SET @had_schedule_check = (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'vehicles'
      AND CONSTRAINT_NAME = 'chk_vehicle_schedule' AND CONSTRAINT_TYPE = 'CHECK'
);
SET @drop_sql = IF(@had_schedule_check > 0,
    'ALTER TABLE vehicles DROP CHECK chk_vehicle_schedule', 'SELECT 1');
PREPARE stmt FROM @drop_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

ALTER TABLE vehicles
    MODIFY COLUMN status ENUM('Pending','Approved','Rejected','Completed')
    NOT NULL DEFAULT 'Pending';

-- Restore the expanded constraint if it existed before. Installations
-- without the original check may contain legacy rows; leave them unchanged.
SET @add_sql = IF(@had_schedule_check > 0,
    'ALTER TABLE vehicles ADD CONSTRAINT chk_vehicle_schedule CHECK ((status IN (''Approved'', ''Completed'') AND registration_date IS NOT NULL AND registration_time IS NOT NULL) OR (status IN (''Pending'', ''Rejected'') AND registration_date IS NULL AND registration_time IS NULL))',
    'SELECT 1');
PREPARE stmt FROM @add_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SHOW COLUMNS FROM vehicles LIKE 'status';
