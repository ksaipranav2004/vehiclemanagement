-- One-time migration from the PREVIOUS VehicleManagementSystem(2).zip schema.
-- Stop Tomcat and back up vehicle_db before running. Do not run on a fresh/new schema.
-- No existing user accounts or vehicle records are deleted.
USE vehicle_db;

-- Preserve old dates rather than misrepresent them as approved appointments.
ALTER TABLE vehicles
    CHANGE COLUMN registration_date legacy_registration_date DATE NULL,
    ADD COLUMN user_id INT NULL AFTER id,
    ADD COLUMN registration_date DATE NULL,
    ADD COLUMN registration_time TIME NULL,
    ADD COLUMN status ENUM('Pending', 'Approved', 'Rejected', 'Completed') NOT NULL DEFAULT 'Pending',
    ADD INDEX idx_vehicles_user_id (user_id),
    ADD CONSTRAINT fk_vehicles_user FOREIGN KEY (user_id) REFERENCES users(id),
    ADD CONSTRAINT chk_vehicle_schedule CHECK (
        (status IN ('Approved', 'Completed') AND registration_date IS NOT NULL AND registration_time IS NOT NULL)
        OR (status IN ('Pending', 'Rejected') AND registration_date IS NULL AND registration_time IS NULL)
    );

-- Previous records had no owner. They remain visible only to admins until a
-- verified owner is assigned. Never assign records automatically to the demo user.
SELECT id, vehicle_number, legacy_registration_date, user_id, status FROM vehicles;
SELECT id, name, username FROM users WHERE role = 'USER';

-- OPTIONAL: after verifying the real owner, replace the two sample IDs and run.
-- UPDATE vehicles v JOIN users u ON u.id = 2 AND u.role = 'USER'
-- SET v.user_id = u.id WHERE v.id = 1 AND v.user_id IS NULL;
