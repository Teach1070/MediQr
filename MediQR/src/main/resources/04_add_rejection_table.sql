-- ========================================================-- MediQR - Migration : Ajout de la table des refus de prescription-- ========================================================-- Cette table enregistre les refus de dispensation par les pharmaciens-- afin de pouvoir les détecter lors d'un rescan ultérieur du QR code.-- ========================================================
CREATE TABLE IF NOT EXISTS prescription_rejection (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    prescription_id INTEGER NOT NULL,
    pharmacist_rpps TEXT,
    rejected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reason TEXT,
    
    CONSTRAINT fk_rejection_prescription 
        FOREIGN KEY (prescription_id) REFERENCES prescription(id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_rejection_prescription ON prescription_rejection(prescription_id);

-- ========================================================-- FIN DU SCRIPT-- ========================================================