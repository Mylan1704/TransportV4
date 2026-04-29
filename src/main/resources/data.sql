-- Seed idempotent pour MySQL (schema JPA courant)
-- Mot de passe bcrypt commun: "password"

-- Utilisateurs
INSERT INTO users (username, password, first_name, last_name, email, phone, created_at)
SELECT 'admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Admin', 'System', 'admin@myl-trans.fr', '0600000000', NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (username, password, first_name, last_name, email, phone, created_at)
SELECT 'jean.dupont', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Jean', 'Dupont', 'jean.dupont@email.com', '0601020304', NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'jean.dupont');

INSERT INTO users (username, password, first_name, last_name, email, phone, created_at)
SELECT 'marie.martin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Marie', 'Martin', 'marie.martin@email.com', '0602030405', NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'marie.martin');

INSERT INTO users (username, password, first_name, last_name, email, phone, created_at)
SELECT 'lucas.bernard', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Lucas', 'Bernard', 'lucas.bernard@email.com', '0603040506', NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'lucas.bernard');

-- Roles
INSERT INTO user_roles (user_id, role)
SELECT u.id, 'ROLE_ADMIN'
FROM users u
WHERE u.username = 'admin'
  AND NOT EXISTS (
    SELECT 1 FROM user_roles ur WHERE ur.user_id = u.id AND ur.role = 'ROLE_ADMIN'
  );

INSERT INTO user_roles (user_id, role)
SELECT u.id, 'ROLE_LYCEEN'
FROM users u
WHERE u.username = 'jean.dupont'
  AND NOT EXISTS (
    SELECT 1 FROM user_roles ur WHERE ur.user_id = u.id AND ur.role = 'ROLE_LYCEEN'
  );

INSERT INTO user_roles (user_id, role)
SELECT u.id, 'ROLE_LYCEEN'
FROM users u
WHERE u.username = 'marie.martin'
  AND NOT EXISTS (
    SELECT 1 FROM user_roles ur WHERE ur.user_id = u.id AND ur.role = 'ROLE_LYCEEN'
  );

INSERT INTO user_roles (user_id, role)
SELECT u.id, 'ROLE_LYCEEN'
FROM users u
WHERE u.username = 'lucas.bernard'
  AND NOT EXISTS (
    SELECT 1 FROM user_roles ur WHERE ur.user_id = u.id AND ur.role = 'ROLE_LYCEEN'
  );

-- Conducteurs
INSERT INTO conducteur (nom, prenom, permis)
SELECT 'Dubois', 'Pierre', 'B123456789'
WHERE NOT EXISTS (SELECT 1 FROM conducteur WHERE permis = 'B123456789');

INSERT INTO conducteur (nom, prenom, permis)
SELECT 'Leroy', 'Michel', 'B987654321'
WHERE NOT EXISTS (SELECT 1 FROM conducteur WHERE permis = 'B987654321');

INSERT INTO conducteur (nom, prenom, permis)
SELECT 'Garcia', 'Jose', 'B456789123'
WHERE NOT EXISTS (SELECT 1 FROM conducteur WHERE permis = 'B456789123');

-- Bus
INSERT INTO bus (numero_bus, carrosserie, marque, modele, max_sieges, capacite, roues, vitres, heure_arrivee)
SELECT 'BUS-001', 'Standard', 'Iveco', 'Urbanway', 20, 20, 6, 10, '09:00:00'
WHERE NOT EXISTS (SELECT 1 FROM bus WHERE numero_bus = 'BUS-001');

INSERT INTO bus (numero_bus, carrosserie, marque, modele, max_sieges, capacite, roues, vitres, heure_arrivee)
SELECT 'BUS-002', 'Standard', 'Mercedes', 'Citaro', 20, 20, 6, 10, '10:00:00'
WHERE NOT EXISTS (SELECT 1 FROM bus WHERE numero_bus = 'BUS-002');

INSERT INTO bus (numero_bus, carrosserie, marque, modele, max_sieges, capacite, roues, vitres, heure_arrivee)
SELECT 'BUS-003', 'Standard', 'MAN', 'Lion City', 20, 20, 6, 10, '11:00:00'
WHERE NOT EXISTS (SELECT 1 FROM bus WHERE numero_bus = 'BUS-003');

-- Assignations bus -> conducteur
UPDATE bus b
JOIN conducteur c ON c.permis = 'B123456789'
SET b.conducteur_id = c.id
WHERE b.numero_bus = 'BUS-001';

UPDATE bus b
JOIN conducteur c ON c.permis = 'B987654321'
SET b.conducteur_id = c.id
WHERE b.numero_bus = 'BUS-002';

UPDATE bus b
JOIN conducteur c ON c.permis = 'B456789123'
SET b.conducteur_id = c.id
WHERE b.numero_bus = 'BUS-003';

-- Composants (pour le module entretien)
INSERT INTO composant (type, date_installation, bus_id)
SELECT 'MOTEUR', DATE_SUB(CURDATE(), INTERVAL 180 DAY), b.id
FROM bus b
WHERE b.numero_bus = 'BUS-001'
  AND NOT EXISTS (
    SELECT 1 FROM composant c WHERE c.bus_id = b.id AND c.type = 'MOTEUR'
  );

INSERT INTO composant (type, date_installation, bus_id)
SELECT 'PNEUS', DATE_SUB(CURDATE(), INTERVAL 120 DAY), b.id
FROM bus b
WHERE b.numero_bus = 'BUS-002'
  AND NOT EXISTS (
    SELECT 1 FROM composant c WHERE c.bus_id = b.id AND c.type = 'PNEUS'
  );

INSERT INTO composant (type, date_installation, bus_id)
SELECT 'FREINAGE', DATE_SUB(CURDATE(), INTERVAL 90 DAY), b.id
FROM bus b
WHERE b.numero_bus = 'BUS-003'
  AND NOT EXISTS (
    SELECT 1 FROM composant c WHERE c.bus_id = b.id AND c.type = 'FREINAGE'
  );

-- Entretiens
INSERT INTO entretien (description, date_entretien, composant_id)
SELECT 'Changement huile et filtres', DATE_SUB(CURDATE(), INTERVAL 5 DAY), c.id
FROM composant c
JOIN bus b ON b.id = c.bus_id
WHERE b.numero_bus = 'BUS-001'
  AND c.type = 'MOTEUR'
  AND NOT EXISTS (
    SELECT 1 FROM entretien e
    WHERE e.composant_id = c.id
      AND e.description = 'Changement huile et filtres'
      AND e.date_entretien = DATE_SUB(CURDATE(), INTERVAL 5 DAY)
  );

INSERT INTO entretien (description, date_entretien, composant_id)
SELECT 'Remplacement pneus', CURDATE(), c.id
FROM composant c
JOIN bus b ON b.id = c.bus_id
WHERE b.numero_bus = 'BUS-002'
  AND c.type = 'PNEUS'
  AND NOT EXISTS (
    SELECT 1 FROM entretien e
    WHERE e.composant_id = c.id
      AND e.description = 'Remplacement pneus'
      AND e.date_entretien = CURDATE()
  );

INSERT INTO entretien (description, date_entretien, composant_id)
SELECT 'Controle general freinage', DATE_ADD(CURDATE(), INTERVAL 5 DAY), c.id
FROM composant c
JOIN bus b ON b.id = c.bus_id
WHERE b.numero_bus = 'BUS-003'
  AND c.type = 'FREINAGE'
  AND NOT EXISTS (
    SELECT 1 FROM entretien e
    WHERE e.composant_id = c.id
      AND e.description = 'Controle general freinage'
      AND e.date_entretien = DATE_ADD(CURDATE(), INTERVAL 5 DAY)
  );

-- Reservations
INSERT INTO reservation (user_id, bus_id, date, heure, status)
SELECT u.id, b.id, CURDATE(), '08:00:00', 'CONFIRMED'
FROM users u
JOIN bus b ON b.numero_bus = 'BUS-001'
WHERE u.username = 'jean.dupont'
  AND NOT EXISTS (
    SELECT 1 FROM reservation r
    WHERE r.user_id = u.id
      AND r.bus_id = b.id
      AND r.date = CURDATE()
      AND r.status <> 'CANCELLED'
  );

INSERT INTO reservation (user_id, bus_id, date, heure, status)
SELECT u.id, b.id, CURDATE(), '08:30:00', 'CONFIRMED'
FROM users u
JOIN bus b ON b.numero_bus = 'BUS-002'
WHERE u.username = 'marie.martin'
  AND NOT EXISTS (
    SELECT 1 FROM reservation r
    WHERE r.user_id = u.id
      AND r.bus_id = b.id
      AND r.date = CURDATE()
      AND r.status <> 'CANCELLED'
  );

INSERT INTO reservation (user_id, bus_id, date, heure, status)
SELECT u.id, b.id, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', 'CONFIRMED'
FROM users u
JOIN bus b ON b.numero_bus = 'BUS-001'
WHERE u.username = 'lucas.bernard'
  AND NOT EXISTS (
    SELECT 1 FROM reservation r
    WHERE r.user_id = u.id
      AND r.bus_id = b.id
      AND r.date = DATE_ADD(CURDATE(), INTERVAL 1 DAY)
      AND r.status <> 'CANCELLED'
  );
