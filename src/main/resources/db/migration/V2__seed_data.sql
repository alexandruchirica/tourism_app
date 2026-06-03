-- V2: Date inițiale de test
-- Admin user (password: Admin@123 — BCrypt cost 12, verified)
INSERT INTO users (username, email, password, full_name, role) VALUES
('admin', 'admin@tourism.com',
 '$2b$12$WyE21qw7zoVWv0qXo5skZ.SCh4er5iALu1UTDPFFI5eDyUpi2NN7i',
 'Administrator', 'ADMIN');

-- Tourist demo (password: Tourist@123 — BCrypt cost 12, verified)
INSERT INTO users (username, email, password, full_name, phone, role) VALUES
('ion.popescu', 'ion@example.com',
 '$2b$12$6wI7D2c4W7wz2zvdhHvBp.KMXVG6z97ZWvc.1O55NSLfYrA3Qgt12',
 'Ion Popescu', '+40722000001', 'TOURIST');

-- Template-uri tururi
INSERT INTO tour_packages (name, description, tour_type, destination, base_price, capacity, available_seats, start_date, end_date, is_template)
VALUES
('Aventura în Carpați', 'Trekking și adrenalină în munții României',
 'ADVENTURE', 'Carpați, România', 750.00, 12, 12, '2026-06-01', '2026-06-08', TRUE),

('Grecia Clasică', 'Istoria și cultura Greciei antice — Atena, Delphi, Olimpia',
 'CULTURAL', 'Atena, Grecia', 1200.00, 20, 20, '2026-07-01', '2026-07-10', TRUE),

('Costa Smeralda Luxury', 'Plaje exclusive în Sardinia cu cazare 5 stele',
 'BEACH', 'Sardinia, Italia', 2500.00, 8, 8, '2026-08-01', '2026-08-14', TRUE),

-- Tururi active (non-template)
('Aventura în Carpați — Vară 2026', 'Trekking și adrenalină în munții României',
 'ADVENTURE', 'Carpați, România', 750.00, 12, 10, '2026-06-15', '2026-06-22', FALSE),

('Grecia Clasică — Iulie 2026', 'Istoria și cultura Greciei antice',
 'CULTURAL', 'Atena, Grecia', 1200.00, 20, 18, '2026-07-05', '2026-07-15', FALSE),

('Sardinia Beach — August 2026', 'Plaje exclusive în Sardinia',
 'BEACH', 'Sardinia, Italia', 2500.00, 8, 6, '2026-08-10', '2026-08-24', FALSE);

-- Itinerariu Composite pentru turul Adventure
WITH tour AS (SELECT id FROM tour_packages WHERE name = 'Aventura în Carpați — Vară 2026')
INSERT INTO itinerary_items (tour_package_id, item_type, title, description, day_number, sort_order)
SELECT t.id, 'DAY', 'Ziua 1 — Sosire și Aclimatizare', 'Transfer din București, cazare la cabană', 1, 1 FROM tour t
UNION ALL
SELECT t.id, 'DAY', 'Ziua 2 — Traseu Bucegi', 'Traseu de 18 km cu ghid montan certificat', 2, 2 FROM tour t
UNION ALL
SELECT t.id, 'DAY', 'Ziua 3-6 — Traversare Făgăraș', 'Cel mai dificil masiv din România', 3, 3 FROM tour t
UNION ALL
SELECT t.id, 'DAY', 'Ziua 7-8 — Întoarcere', 'Ruta panoramică prin Transfăgărășan', 7, 4 FROM tour t;
