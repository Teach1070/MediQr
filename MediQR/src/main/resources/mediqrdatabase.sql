-- ========================================================
-- MediQR - Schéma de base de données SQLite
-- ========================================================
-- Ce script crée toutes les tables pour l'application
-- Compatible : SQLite 3.x
-- ========================================================

-- Activer les clés étrangères (nécessaire pour SQLite!)
PRAGMA foreign_keys = ON;

-- ========================================================
-- TABLE : patient
-- ========================================================
CREATE TABLE IF NOT EXISTS patient (
    social_security_number TEXT PRIMARY KEY,
    last_name TEXT NOT NULL,
    first_name TEXT NOT NULL,
    birth_date DATE NOT NULL,
    phone TEXT,
    email TEXT,
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Contrainte de format SSN (15 chiffres)
    CONSTRAINT chk_ssn_format CHECK (social_security_number GLOB '[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]')
);

-- Trigger pour mettre à jour updated_at automatiquement
CREATE TRIGGER IF NOT EXISTS patient_updated_at 
AFTER UPDATE ON patient
BEGIN
    UPDATE patient SET updated_at = CURRENT_TIMESTAMP 
    WHERE social_security_number = NEW.social_security_number;
END;

-- ========================================================
-- TABLE : doctor
-- ========================================================
CREATE TABLE IF NOT EXISTS doctor (
    rpps TEXT PRIMARY KEY,
    last_name TEXT NOT NULL,
    first_name TEXT NOT NULL,
    specialty TEXT,
    phone TEXT,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    active INTEGER DEFAULT 1 CHECK (active IN (0, 1)),
    inactivation_reason TEXT CHECK (
        inactivation_reason IS NULL OR 
        inactivation_reason IN ('DECEASED', 'REMOVED', 'RETIRED', 'SUSPENDED')
    ),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Contrainte RPPS (11 chiffres)
    CONSTRAINT chk_doctor_rpps CHECK (rpps GLOB '[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]')
);

CREATE TRIGGER IF NOT EXISTS doctor_updated_at 
AFTER UPDATE ON doctor
BEGIN
    UPDATE doctor SET updated_at = CURRENT_TIMESTAMP 
    WHERE rpps = NEW.rpps;
END;

-- ========================================================
-- TABLE : pharmacist
-- ========================================================
CREATE TABLE IF NOT EXISTS pharmacist (
    rpps TEXT PRIMARY KEY,
    last_name TEXT NOT NULL,
    first_name TEXT NOT NULL,
    phone TEXT,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_pharmacist_rpps CHECK (rpps GLOB '[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]')
);

CREATE TRIGGER IF NOT EXISTS pharmacist_updated_at 
AFTER UPDATE ON pharmacist
BEGIN
    UPDATE pharmacist SET updated_at = CURRENT_TIMESTAMP 
    WHERE rpps = NEW.rpps;
END;

-- ========================================================
-- TABLE : medicine
-- ========================================================
CREATE TABLE IF NOT EXISTS medicine (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    form TEXT,
    dosage TEXT,
    active INTEGER DEFAULT 1 CHECK (active IN (0, 1)),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TRIGGER IF NOT EXISTS medicine_updated_at 
AFTER UPDATE ON medicine
BEGIN
    UPDATE medicine SET updated_at = CURRENT_TIMESTAMP 
    WHERE id = NEW.id;
END;

-- ========================================================
-- TABLE : prescription
-- ========================================================
CREATE TABLE IF NOT EXISTS prescription (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    number TEXT NOT NULL UNIQUE,
    patient_ssn TEXT NOT NULL,
    doctor_rpps TEXT NOT NULL,
    issue_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expiration_date TIMESTAMP NOT NULL,
    status TEXT DEFAULT 'ACTIVE',
    global_comment TEXT,
    qr_code_data TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Clés étrangères
    CONSTRAINT fk_prescription_patient 
        FOREIGN KEY (patient_ssn) REFERENCES patient(social_security_number)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_prescription_doctor 
        FOREIGN KEY (doctor_rpps) REFERENCES doctor(rpps)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    
    -- Contraintes de validation
    CONSTRAINT chk_prescription_status CHECK (
        status IN ('ACTIVE', 'IN_PROGRESS', 'PARTIALLY_DISPENSED', 'DISPENSED', 'EXPIRED', 'CANCELLED')
    ),
    CONSTRAINT chk_expiration_after_issue CHECK (expiration_date > issue_date)
);

CREATE TRIGGER IF NOT EXISTS prescription_updated_at 
AFTER UPDATE ON prescription
BEGIN
    UPDATE prescription SET updated_at = CURRENT_TIMESTAMP 
    WHERE id = NEW.id;
END;

-- Index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_prescription_patient ON prescription(patient_ssn);
CREATE INDEX IF NOT EXISTS idx_prescription_doctor ON prescription(doctor_rpps);
CREATE INDEX IF NOT EXISTS idx_prescription_status ON prescription(status);
CREATE INDEX IF NOT EXISTS idx_prescription_expiration ON prescription(expiration_date);

-- ========================================================
-- TABLE : prescription_item
-- ========================================================
CREATE TABLE IF NOT EXISTS prescription_item (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    prescription_id INTEGER NOT NULL,
    medicine_id INTEGER NOT NULL,
    dosage_instructions TEXT,
    frequency TEXT,
    duration TEXT,
    prescribed_quantity INTEGER NOT NULL DEFAULT 1 CHECK (prescribed_quantity > 0),
    dispensed_quantity INTEGER DEFAULT 0 CHECK (dispensed_quantity >= 0),
    specific_comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_item_prescription 
        FOREIGN KEY (prescription_id) REFERENCES prescription(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_item_medicine 
        FOREIGN KEY (medicine_id) REFERENCES medicine(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_dispensed_not_exceed CHECK (dispensed_quantity <= prescribed_quantity)
);

CREATE TRIGGER IF NOT EXISTS prescription_item_updated_at 
AFTER UPDATE ON prescription_item
BEGIN
    UPDATE prescription_item SET updated_at = CURRENT_TIMESTAMP 
    WHERE id = NEW.id;
END;

-- ========================================================
-- TABLE : dispensation
-- ========================================================
CREATE TABLE IF NOT EXISTS dispensation (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    prescription_id INTEGER NOT NULL,
    pharmacist_rpps TEXT NOT NULL,
    dispensation_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    type TEXT NOT NULL DEFAULT 'COMPLETE',
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_dispensation_prescription 
        FOREIGN KEY (prescription_id) REFERENCES prescription(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_dispensation_pharmacist 
        FOREIGN KEY (pharmacist_rpps) REFERENCES pharmacist(rpps)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_dispensation_type CHECK (
        type IN ('COMPLETE', 'PARTIAL')
    )
);

-- ========================================================
-- TABLE : dispensation_item
-- ========================================================
CREATE TABLE IF NOT EXISTS dispensation_item (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    dispensation_id INTEGER NOT NULL,
    prescription_item_id INTEGER NOT NULL,
    dispensed_quantity INTEGER NOT NULL CHECK (dispensed_quantity > 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_disp_item_dispensation 
        FOREIGN KEY (dispensation_id) REFERENCES dispensation(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_disp_item_prescription_item 
        FOREIGN KEY (prescription_item_id) REFERENCES prescription_item(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT uq_dispensation_item UNIQUE (dispensation_id, prescription_item_id)
);

-- ========================================================
-- TABLE : audit_log (Journal d'audit)
-- ========================================================
CREATE TABLE IF NOT EXISTS audit_log (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_id TEXT,
    user_type TEXT,
    action TEXT NOT NULL,
    entity_type TEXT NOT NULL,
    entity_id TEXT,
    details TEXT,
    ip_address TEXT
);

-- Index pour l'audit
CREATE INDEX IF NOT EXISTS idx_audit_timestamp ON audit_log(timestamp);
CREATE INDEX IF NOT EXISTS idx_audit_user ON audit_log(user_id);
CREATE INDEX IF NOT EXISTS idx_audit_action ON audit_log(action);

-- ========================================================
-- VUES UTILES
-- ========================================================

-- Vue : Résumé des prescriptions avec info patient et médecin
CREATE VIEW IF NOT EXISTS view_prescription_summary AS
SELECT 
    p.id,
    p.number,
    p.status,
    p.issue_date,
    p.expiration_date,
    pat.social_security_number AS patient_ssn,
    pat.first_name || ' ' || pat.last_name AS patient_name,
    d.rpps AS doctor_rpps,
    d.first_name || ' ' || d.last_name AS doctor_name,
    d.specialty AS doctor_specialty
FROM prescription p
JOIN patient pat ON p.patient_ssn = pat.social_security_number
JOIN doctor d ON p.doctor_rpps = d.rpps;

-- Vue : Quantités restantes à dispenser par prescription
CREATE VIEW IF NOT EXISTS view_prescription_remaining AS
SELECT 
    pi.id AS prescription_item_id,
    pi.prescription_id,
    p.number AS prescription_number,
    m.name AS medicine_name,
    pi.prescribed_quantity,
    pi.dispensed_quantity,
    (pi.prescribed_quantity - pi.dispensed_quantity) AS remaining_quantity,
    CASE 
        WHEN pi.dispensed_quantity = 0 THEN 'NOT_STARTED'
        WHEN pi.dispensed_quantity < pi.prescribed_quantity THEN 'PARTIAL'
        ELSE 'COMPLETE'
    END AS dispensation_status
FROM prescription_item pi
JOIN prescription p ON pi.prescription_id = p.id
JOIN medicine m ON pi.medicine_id = m.id;

-- ========================================================
-- FIN DU SCRIPT
-- ========================================================
