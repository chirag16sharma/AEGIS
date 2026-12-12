-- V2__seed_data.sql
-- Seed data for infrastructure_db
-- Test password for all five accounts: AegisTest@123
-- BCrypt cost factor: 10
-- Confirm Dev A's Spring Security BCryptPasswordEncoder compatibility before merging/applying.
-- Once a Flyway migration has been applied, do not edit it; use a new migration instead.

-- 1. users: one test account for each role
INSERT INTO users (user_id, name, email, password_hash, role) VALUES
(1, 'Admin', 'admin@aegis.com', '$2a$10$UV0iTfT7htIhUXTFstKvAu5OBUp3jSQk22Rk2G/xk.9Aj6v0UyJai', 'admin'),
(2, 'Officer', 'officer@aegis.com', '$2a$10$pm1S29bGDd1g.F.GpgXcOOUp3cMEBOiFAH5kyunGGUViYthdrGUBm', 'officer'),
(3, 'Citizen', 'citizen@aegis.com', '$2a$10$gfrYeCnyHMyQR2IvyzyJc..781dC8fMwvThDP3dulUZHYd6WMgCIu', 'citizen'),
(4, 'Supervisor', 'supervisor@aegis.com', '$2a$10$UISG9bTd17ombulm9Q84RutSujYzj/N5Ez7k8IALZxhrgPbLC7806', 'supervisor'),
(5, 'Worker', 'worker@aegis.com', '$2a$10$d0liyClHBdz8SJx5LgHr4.rd/7RCg2TcKs7XgDczA5lcLGi3/p4Ri', 'worker');

-- 2. assets
INSERT INTO assets
(asset_id, name, category, location_lat, location_lng, condition_status, photo_url, created_by)
VALUES
(1, 'Main Road', 'road', 12.9166000, 77.6101000, 'good', NULL, 1),
(2, 'Street Light 1', 'streetlight', 12.9170000, 77.6105000, 'poor', NULL, 1),
(3, 'City Bridge', 'bridge', 12.9180000, 77.6110000, 'fair', NULL, 1),
(4, 'Central Park', 'park', 12.9190000, 77.6120000, 'good', NULL, 1),
(5, 'Drainage Line', 'drain', 12.9200000, 77.6130000, 'critical', NULL, 1),
(6, 'Water Pipeline', 'pipeline', 12.9210000, 77.6140000, 'poor', NULL, 1),
(7, 'Community Hall', 'building', 12.9220000, 77.6150000, 'good', NULL, 1),
(8, 'Market Road', 'road', 12.9230000, 77.6160000, 'fair', NULL, 1),
(9, 'Street Light 2', 'streetlight', 12.9240000, 77.6170000, 'critical', NULL, 1),
(10, 'Public Garden', 'park', 12.9250000, 77.6180000, 'good', NULL, 1);

-- 3. reports
INSERT INTO reports
(report_id, asset_id, description, category, location_lat, location_lng, photo_url, status, priority, reported_by)
VALUES
(1, 1, 'Potholes found on main road', 'road', 12.9716000, 77.5946000, NULL, 'reported', 'high', 3),
(2, 2, 'Street light is not working', 'streetlight', 12.9720000, 77.5950000, NULL, 'under_review', 'medium', 3),
(3, 3, 'Cracks found on city bridge', 'bridge', 12.9730000, 77.5960000, NULL, 'assigned', 'critical', 2),
(4, 4, 'Park requires maintenance', 'park', 12.9740000, 77.5970000, NULL, 'in_progress', 'low', 3),
(5, 5, 'Drainage blockage reported', 'drain', 12.9750000, 77.5980000, NULL, 'completed', 'high', 3),
(6, 6, 'Water pipeline leakage', 'pipeline', 12.9760000, 77.5990000, NULL, 'verified', 'critical', 2),
(7, 7, 'Community hall needs repair', 'building', 12.9770000, 77.6000000, NULL, 'reported', 'medium', 3),
(8, 8, 'Road surface damaged', 'road', 12.9780000, 77.6010000, NULL, 'under_review', 'high', 4),
(9, 9, 'Street light flickering', 'streetlight', 12.9790000, 77.6020000, NULL, 'assigned', 'low', 3),
(10, 10, 'Garden maintenance required', 'park', 12.9800000, 77.6030000, NULL, 'in_progress', 'medium', 4);

-- 4. workers
INSERT INTO workers (worker_id, user_id, department, contact, availability) VALUES
(1, 5, 'Road Maintenance', '9876543210', 'Available'),
(2, 5, 'Electrical', '9876543211', 'Available'),
(3, 5, 'Water Supply', '9876543212', 'Busy'),
(4, 5, 'Drainage', '9876543213', 'Available'),
(5, 5, 'Parks Department', '9876543214', 'Busy');

-- 5. workorders
INSERT INTO workorders
(work_order_id, report_id, worker_id, priority, due_date, assigned_by, assigned_at) VALUES
(1, 1, 1, 'high', '2026-12-12', 2, '2026-12-09 00:37:22'),
(2, 3, 2, 'critical', '2026-12-13', 2, '2026-12-09 00:37:22'),
(3, 5, 3, 'high', '2026-12-14', 1, '2026-12-09 00:37:22'),
(4, 8, 4, 'medium', '2026-12-15', 2, '2026-12-09 00:37:22'),
(5, 10, 5, 'low', '2026-12-16', 1, '2026-12-09 00:37:22');

-- 6. statushistory
INSERT INTO statushistory
(history_id, report_id, status, updated_by, updated_at, notes) VALUES
(1, 1, 'reported', 3, '2026-12-09 00:38:25', 'New pothole issue reported'),
(2, 3, 'assigned', 2, '2026-12-09 00:38:25', 'Assigned to maintenance worker'),
(3, 5, 'completed', 2, '2026-12-09 00:38:25', 'Drainage blockage repaired'),
(4, 8, 'under_review', 4, '2026-12-09 00:38:25', 'Road damage inspection pending'),
(5, 10, 'in_progress', 2, '2026-12-09 00:38:25', 'Garden maintenance started');

-- Set next AUTO_INCREMENT values for predictable IDs on a fresh database.
ALTER TABLE users AUTO_INCREMENT = 6;
ALTER TABLE assets AUTO_INCREMENT = 11;
ALTER TABLE reports AUTO_INCREMENT = 11;
ALTER TABLE workers AUTO_INCREMENT = 6;
ALTER TABLE workorders AUTO_INCREMENT = 6;
ALTER TABLE statushistory AUTO_INCREMENT = 6;
