-- ========================================================
-- MediQR - Données de test pour SQLite
-- ========================================================
-- Ce script insère des données de test pour le développement
-- À exécuter APRES mediqrdatabase.sql
-- ========================================================

-- ========================================================
-- PATIENTS
-- ========================================================
INSERT INTO patient (social_security_number, last_name, first_name, birth_date, phone, email, address) VALUES
('187065432109876', 'MARTIN', 'Jean', '1985-03-15', '0612345678', 'jean.martin@email.com', '12 Rue de la Paix, 75001 Paris'),
('287065432109877', 'DUBOIS', 'Marie', '1990-07-22', '0623456789', 'marie.dubois@email.com', '45 Avenue des Champs-Élysées, 75008 Paris'),
('387065432109878', 'BERNARD', 'Pierre', '1978-11-30', '0634567890', 'pierre.bernard@email.com', '8 Boulevard Saint-Germain, 75005 Paris'),
('487065432109879', 'PETIT', 'Sophie', '1995-01-10', '0645678901', 'sophie.petit@email.com', '23 Rue de Rivoli, 75004 Paris'),
('587065432109880', 'ROBERT', 'Lucas', '1982-09-05', '0656789012', 'lucas.robert@email.com', '56 Rue du Faubourg Saint-Honoré, 75008 Paris'),
('687065432109881', 'RICHARD', 'Emma', '2000-05-18', '0667890123', 'emma.richard@email.com', '14 Place de la Concorde, 75001 Paris'),
('787065432109882', 'DURAND', 'Thomas', '1975-12-03', '0678901234', 'thomas.durand@email.com', '89 Rue de la Pompe, 75116 Paris'),
('887065432109883', 'LEROY', 'Julie', '1988-04-25', '0689012345', 'julie.leroy@email.com', '34 Rue des Saints-Pères, 75007 Paris');

-- ========================================================
-- DOCTEURS
-- ========================================================
-- Mot de passe hashé : "password123" (bcrypt ou équivalent)
-- En production, utilisez un vrai hash !
INSERT INTO doctor (rpps, last_name, first_name, specialty, phone, email, password_hash, active) VALUES
('12345678901', 'MOREAU', 'Dr. Philippe', 'Médecine générale', '0142345678', 'p.moreau@medecin.fr', '$2a$10$N9qo8uLOickgx2ZMRZoMyO6A', 1),
('12345678902', 'SIMON', 'Dr. Nathalie', 'Cardiologie', '0143456789', 'n.simon@medecin.fr', '$2a$10$N9qo8uLOickgx2ZMRZoMyO6A', 1),
('12345678903', 'LAURENT', 'Dr. Antoine', 'Pédiatrie', '0144567890', 'a.laurent@medecin.fr', '$2a$10$N9qo8uLOickgx2ZMRZoMyO6A', 1),
('12345678904', 'MICHEL', 'Dr. Christine', 'Dermatologie', '0145678901', 'c.michel@medecin.fr', '$2a$10$N9qo8uLOickgx2ZMRZoMyO6A', 1),
('12345678905', 'GARCIA', 'Dr. Nicolas', 'Ophtalmologie', '0146789012', 'n.garcia@medecin.fr', '$2a$10$N9qo8uLOickgx2ZMRZoMyO6A', 0);

-- ========================================================
-- PHARMACIENS
-- ========================================================
INSERT INTO pharmacist (rpps, last_name, first_name, phone, email, password_hash) VALUES
('98765432101', 'ROUX', 'Paul', '0151234567', 'p.roux@pharmacie.fr', '$2a$10$N9qo8uLOickgx2ZMRZoMyO6A'),
('98765432102', 'FOURNIER', 'Isabelle', '0152345678', 'i.fournier@pharmacie.fr', '$2a$10$N9qo8uLOickgx2ZMRZoMyO6A'),
('98765432103', 'GIRARD', 'Michel', '0153456789', 'm.girard@pharmacie.fr', '$2a$10$N9qo8uLOickgx2ZMRZoMyO6A');

-- ========================================================
-- MÉDICAMENTS
-- ========================================================
INSERT INTO medicine (name, form, dosage, active) VALUES
('Doliprane', 'Comprimé', '500mg', 1),
('Doliprane', 'Comprimé', '1000mg', 1),
('Advil', 'Comprimé', '200mg', 1),
('Advil', 'Comprimé', '400mg', 1),
('Amoxicilline', 'Gélule', '500mg', 1),
('Amoxicilline', 'Gélule', '1g', 1),
('Oméprazole', 'Gélule', '20mg', 1),
('Levothyrox', 'Comprimé', '75µg', 1),
('Levothyrox', 'Comprimé', '100µg', 1),
('Metformine', 'Comprimé', '500mg', 1),
('Metformine', 'Comprimé', '850mg', 1),
('Amlodipine', 'Comprimé', '5mg', 1),
('Amlodipine', 'Comprimé', '10mg', 1),
('Ventoline', 'Inhalateur', '100µg/dose', 1),
('Sertraline', 'Comprimé', '50mg', 1),
('Ibuprofène', 'Comprimé', '200mg', 1),
('Paracétamol', 'Comprimé', '500mg', 1),
('Esomeprazole', 'Gélule', '40mg', 1),
('Aspirine', 'Comprimé', '500mg', 1),
('Aspirine Cardio', 'Comprimé', '75mg', 1);

-- ========================================================
-- PRESCRIPTIONS
-- ========================================================
INSERT INTO prescription (number, patient_ssn, doctor_rpps, issue_date, expiration_date, status, global_comment, qr_code_data) VALUES
('ORD-2026-000001', '187065432109876', '12345678901', '2026-04-01 09:30:00', '2026-07-01 23:59:59', 'ACTIVE', 'Renouvellement traitement chronique', 'MEDIQR|ORD-2026-000001|12345678901|187065432109876|20260401'),
('ORD-2026-000002', '287065432109877', '12345678902', '2026-04-05 14:15:00', '2026-05-05 23:59:59', 'ACTIVE', 'Infection urinaire', 'MEDIQR|ORD-2026-000002|12345678902|287065432109877|20260405'),
('ORD-2026-000003', '387065432109878', '12345678901', '2026-04-08 10:00:00', '2026-07-08 23:59:59', 'PARTIALLY_DISPENSED', 'Hypertension artérielle - Traitement de fond', 'MEDIQR|ORD-2026-000003|12345678901|387065432109878|20260408'),
('ORD-2026-000004', '487065432109879', '12345678903', '2026-04-10 11:30:00', '2026-05-10 23:59:59', 'ACTIVE', 'Angine - 10 jours de traitement', 'MEDIQR|ORD-2026-000004|12345678903|487065432109879|20260410'),
('ORD-2026-000005', '187065432109876', '12345678902', '2026-03-15 16:45:00', '2026-04-15 23:59:59', 'EXPIRED', 'Douleurs thoraciques - Bilan effectué', 'MEDIQR|ORD-2026-000005|12345678902|187065432109876|20260315'),
('ORD-2026-000006', '587065432109880', '12345678901', '2026-04-11 08:00:00', '2026-07-11 23:59:59', 'ACTIVE', 'Diabète type 2 - Nouveau traitement', 'MEDIQR|ORD-2026-000006|12345678901|587065432109880|20260411'),
('ORD-2026-000007', '687065432109881', '12345678903', '2026-04-11 09:15:00', '2026-05-11 23:59:59', 'ACTIVE', 'Allergie saisonnière', 'MEDIQR|ORD-2026-000007|12345678903|687065432109881|20260411'),
('ORD-2026-000008', '787065432109882', '12345678904', '2026-04-09 15:30:00', '2026-05-09 23:59:59', 'ACTIVE', 'Dermatite - Traitement local', 'MEDIQR|ORD-2026-000008|12345678904|787065432109882|20260409'),
('ORD-2026-000009', '887065432109883', '12345678902', '2026-04-11 10:45:00', '2026-10-11 23:59:59', 'ACTIVE', 'Problèmes de thyroïde', 'MEDIQR|ORD-2026-000009|12345678902|887065432109883|20260411'),
('ORD-2026-000010', '287065432109877', '12345678901', '2026-04-06 14:00:00', '2026-04-06 23:59:59', 'DISPENSED', 'Migraine - Traitement symptomatique', 'MEDIQR|ORD-2026-000010|12345678901|287065432109877|20260406');

-- ========================================================
-- PRESCRIPTION ITEMS
-- ========================================================
INSERT INTO prescription_item (prescription_id, medicine_id, dosage_instructions, frequency, duration, prescribed_quantity, dispensed_quantity, specific_comment) VALUES
-- ORD-2026-000001 (MARTIN Jean - Traitement chronique)
(1, 7, '1 gélule le matin à jeun', '1 fois par jour', '3 mois', 90, 0, 'À prendre 30 minutes avant le petit-déjeuner'),
(1, 8, '1 comprimé le matin', '1 fois par jour', '3 mois', 90, 0, NULL),

-- ORD-2026-000002 (DUBOIS Marie - Infection urinaire)
(2, 5, '1 gélule matin et soir', '2 fois par jour', '7 jours', 14, 0, 'À prendre pendant les repas'),
(2, 16, '1 comprimé en cas de douleur', 'Maximum 3 fois par jour', '7 jours', 10, 0, 'Ne pas dépasser 3 comprimés par jour'),

-- ORD-2026-000003 (BERNARD Pierre - Hypertension)
(3, 12, '1 comprimé le soir', '1 fois par jour', '3 mois', 90, 30, 'Déjà dispensé pour 1 mois'),
(3, 19, '1 comprimé le soir', '1 fois par jour', '3 mois', 90, 30, 'Cardio-protecteur'),

-- ORD-2026-000004 (PETIT Sophie - Angine)
(4, 6, '1 gélule matin, midi et soir', '3 fois par jour', '10 jours', 30, 0, 'Respecter les 10 jours de traitement même si amélioration'),
(4, 1, '1 comprimé en cas de fièvre', 'Maximum 4 fois par jour', '10 jours', 20, 0, 'Ne pas dépasser 4g par jour'),

-- ORD-2026-000005 (MARTIN Jean - Expirée)
(5, 17, '1 comprimé si douleur', 'Au besoin', '1 mois', 20, 5, 'Ordonnance expirée'),

-- ORD-2026-000006 (ROBERT Lucas - Diabète)
(6, 10, '1 comprimé au déjeuner', '1 fois par jour', '3 mois', 90, 0, 'Première prescription - Surveillance glycémie'),
(6, 7, '1 gélule le matin', '1 fois par jour', '3 mois', 90, 0, 'Protection gastrique'),

-- ORD-2026-000007 (RICHARD Emma - Allergie)
(7, 17, '1 comprimé matin et soir', '2 fois par jour', '15 jours', 30, 0, 'En cas d''éternuements ou démangeaisons'),

-- ORD-2026-000008 (DURAND Thomas - Dermatite)
(8, 18, '1 gélule le matin', '1 fois par jour', '1 mois', 30, 0, NULL),

-- ORD-2026-000009 (LEROY Julie - Thyroïde)
(9, 8, '1 comprimé le matin à jeun', '1 fois par jour', '6 mois', 180, 0, 'À prendre 30 minutes avant le petit-déjeuner, contrôle TSH dans 3 mois'),

-- ORD-2026-000010 (DUBOIS Marie - Dispensée)
(10, 4, '1 comprimé au début de la crise', 'Maximum 3 par jour', '2 jours', 6, 6, 'Tous les comprimés ont été dispensés');

-- ========================================================
-- DISPENSATIONS
-- ========================================================
INSERT INTO dispensation (prescription_id, pharmacist_rpps, dispensation_date, type, comment) VALUES
-- Dispensation partielle de l'ordonnance 3 (BERNARD Pierre)
(3, '98765432101', '2026-04-08 17:30:00', 'PARTIAL', 'Dispensation pour 1 mois, renouvelable 2 fois'),

-- Dispensation complète de l'ordonnance 10 (DUBOIS Marie - Migraine)
(10, '98765432101', '2026-04-06 15:00:00', 'COMPLETE', 'Patient connue, vérification identité effectuée'),

-- Dispensation partielle de l'ordonnance 5 (expirée mais historique)
(5, '98765432102', '2026-03-16 10:00:00', 'PARTIAL', 'Patient n''a pris que 5 comprimés');

-- ========================================================
-- DISPENSATION ITEMS
-- ========================================================
INSERT INTO dispensation_item (dispensation_id, prescription_item_id, dispensed_quantity) VALUES
-- Dispensation 1 (Prescription 3)
(1, 3, 30),  -- Amlodipine 5mg : 30 sur 90
(1, 4, 30),  -- Aspirine Cardio : 30 sur 90

-- Dispensation 2 (Prescription 10)
(2, 16, 6),  -- Ibuprofène 400mg : 6 sur 6 (tout)

-- Dispensation 3 (Prescription 5 - expirée)
(3, 5, 5);   -- Paracétamol : 5 sur 20

-- ========================================================
-- JOURNAL D'AUDIT (exemples)
-- ========================================================
INSERT INTO audit_log (timestamp, user_id, user_type, action, entity_type, entity_id, details) VALUES
('2026-04-11 08:00:00', '12345678901', 'DOCTOR', 'LOGIN', 'SESSION', '12345678901', 'Connexion depuis poste médical 1'),
('2026-04-11 08:15:00', '12345678901', 'DOCTOR', 'CREATE', 'PRESCRIPTION', '6', 'Création ordonnance ORD-2026-000006 pour patient 587065432109880'),
('2026-04-11 09:15:00', '12345678903', 'DOCTOR', 'LOGIN', 'SESSION', '12345678903', 'Connexion depuis poste médical 2'),
('2026-04-11 09:20:00', '12345678903', 'DOCTOR', 'CREATE', 'PRESCRIPTION', '7', 'Création ordonnance ORD-2026-000007 pour patient 687065432109881'),
('2026-04-11 10:45:00', '12345678902', 'DOCTOR', 'CREATE', 'PRESCRIPTION', '9', 'Création ordonnance ORD-2026-000009 pour patient 887065432109883'),
('2026-04-11 15:30:00', '98765432101', 'PHARMACIST', 'LOGIN', 'SESSION', '98765432101', 'Connexion pharmacie centrale'),
('2026-04-11 15:32:00', '98765432101', 'PHARMACIST', 'VIEW', 'PRESCRIPTION', '3', 'Consultation ordonnance ORD-2026-000003'),
('2026-04-11 15:35:00', '98765432101', 'PHARMACIST', 'VIEW', 'PATIENT', '387065432109878', 'Consultation dossier patient BERNARD Pierre'),
('2026-04-11 16:00:00', '98765432102', 'PHARMACIST', 'SCAN_QR', 'PRESCRIPTION', '9', 'Scan QR code ordonnance ORD-2026-000009');

-- ========================================================
-- FIN DU SCRIPT
-- ========================================================
