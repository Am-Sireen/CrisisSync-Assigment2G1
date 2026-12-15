-- CrisisSync prototype (G16) - run ONCE in MySQL Workbench (not from the prototype code).
-- Script as given in Assignment 2, part B, section 2.

CREATE DATABASE IF NOT EXISTS crisissync_proto;
USE crisissync_proto;

CREATE TABLE Equipment (
    equipment_id       INT PRIMARY KEY,
    equipment_type     VARCHAR(50) NOT NULL,
    status             VARCHAR(30) NOT NULL,
    current_station_id INT NOT NULL,
    engine_hours       INT NOT NULL,
    last_status_update DATETIME NOT NULL,
    version            INT NOT NULL DEFAULT 1
);

INSERT INTO Equipment VALUES
(101, 'Ambulance',           'Available',    1, 420,  NOW(), 1),
(102, 'FireTruck',           'Available',    1, 890,  NOW(), 1),
(103, 'Bulldozer',           'OutOfService', 2, 1540, NOW(), 1),
(104, 'DecontaminationTent', 'Available',    3, 110,  NOW(), 1),
(105, 'Generator',           'Reserved',     2, 630,  NOW(), 1);

SELECT * FROM Equipment;

-- Before each Race Condition demo, put item 101 back to Available / version 1:
-- UPDATE Equipment SET status = 'Available', current_station_id = 1, version = 1 WHERE equipment_id = 101;
