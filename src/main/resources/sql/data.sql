INSERT INTO spacecraft (id, dtype, name, manufacturer, crew_capacity, cost, type, operational, life_support) VALUES
 (1, 'CrewedSpacecraft', 'Columbia', 'Rockwell', 7, 1960000000, 'SHUTTLE', false, true),
 (2, 'CrewedSpacecraft', 'Dragon', 'SpaceX', 4, 160000000, 'LANDER', true, true),
 (3, 'CrewedSpacecraft', 'Soyuz', 'RSC Energia', 3, 80000000, 'LANDER', true, true),
 (4, 'Spacecraft', 'Viking 1', 'NASA', 0, 1000000000, 'PROBE', false, NULL),
 (5, 'Spacecraft', 'Hubble', 'Lockheed Martin', 0, 2500000000, 'SATELLITE', true, NULL);

INSERT INTO astronaut (id, full_name, birth_date, missions_completed, salary, specialization, active, image) VALUES
 (1, 'Neil Armstrong', '1930-08-05', 2, 75000, 'PILOT', false, 'armstrong.jpg'),
 (2, 'Buzz Aldrin', '1930-01-20', 2, 74000, 'ENGINEER', false, 'aldrin.jpg'),
 (3, 'Michael Collins', '1930-10-31', 1, 72000, 'PILOT', false, 'collins.jpg'),
 (4, 'Chris Hadfield', '1959-08-29', 3, 80000, 'COMMANDER', true, 'hadfield.jpg'),
 (5, 'Sally Ride', '1951-05-26', 2, 78000, 'SCIENTIST', false, 'ride.jpg');

INSERT INTO mission (id, name, mission_type, launch_date, duration_days, budget, success, image, spacecraft_id) VALUES
 (1, 'Apollo 11', 'LUNAR', '1969-07-16', 8, 355000000, true, 'apollo.png', 2),
 (2, 'STS-1', 'ORBITAL', '1981-04-12', 2, 180000000, true, 'sts.png', 1),
 (3, 'Mars Pathfinder', 'MARS', '1996-12-04', 85, 280000000, true, 'mars.png', 4),
 (4, 'ISS Expedition 35', 'ORBITAL', '2013-03-15', 146, 450000000, true, 'iss.png', 3),
 (5, 'Voyager 1', 'DEEP_SPACE', '1977-09-05', 9999, 250000000, true, 'voyager.png', 5);

INSERT INTO mission_assignment (mission_id, astronaut_id, role, crew_position) VALUES
 (1, 1, 'COMMANDER', 1), (1, 2, 'PILOT', 2), (1, 3, 'MISSION_SPECIALIST', 3),
 (2, 4, 'COMMANDER', 1), (3, 5, 'SCIENCE_OFFICER', 1),
 (4, 4, 'COMMANDER', 1), (4, 5, 'SCIENCE_OFFICER', 2), (5, 5, 'SCIENCE_OFFICER', 1);

ALTER TABLE spacecraft ALTER COLUMN id RESTART WITH 6;
ALTER TABLE astronaut ALTER COLUMN id RESTART WITH 6;
ALTER TABLE mission ALTER COLUMN id RESTART WITH 6;
