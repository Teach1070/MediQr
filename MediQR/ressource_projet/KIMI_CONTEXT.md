# 🤖 Contexte pour Kimi - Projet MediQR

> **Fichier de référence rapide** - À lire systématiquement lors de chaque intervention

---

## 📌 Vue d'ensemble du projet

**MediQR** est une application Java de gestion de prescriptions médicales avec :
- Génération de QR codes pour sécuriser les ordonnances
- Lecture de QR codes via douchette D5100Y 2D USB
- Architecture MVC/MVP avec pattern Repository
- Interface JavaFX (FXML)
- Base de données relationnelle

---

## 👥 Équipe et répartition

| Membre | Branche | Responsabilités | Priorité |
|--------|---------|-----------------|----------|
| **Adem** | `adem` | Gestion des patients + Système QR Code + Journal d'audit | CRITIQUE |
| **Elias** | `main` | Gestion des prescriptions (création, détails, historique) | Dépend de Adem |

### 🔗 Dépendances critiques
Elias a besoin de ces méthodes de Adem pour fonctionner :
- `PatientService.getPatientBySSN(String ssn)` → retourne un Patient
- `PatientService.patientExists(String ssn)` → retourne boolean
- `QRCodeService.decodeQRCode(String qrData)` → pour lire les QR
- `AuditService.logPrescriptionViewed(...)` → pour tracer les consultations

---

## 🏗️ Architecture technique

### Structure des packages
```
com.medimanager
├── Main.java
├── controller/     ← JavaFX Controllers (FXML)
├── service/        ← Logique métier
├── repository/     ← Accès BDD (pattern Repository)
├── model/          ← Entités (POJO)
└── util/           → Utilitaires (QR, Hash, Validation)
```

### Stack technique
- **UI** : JavaFX + FXML
- **BDD** : **SQLite** (fichier local, pas de serveur nécessaire!)
- **QR Code** : ZXing (librairie imposée)
- **Build** : Maven (pom.xml présent)
- **Modules** : module-info.java requis
- **Tests** : JUnit 5 + Mockito (couverture >80%)

---

## 🗄️ Schéma de données (tables principales)

| Table | Clé primaire | Description |
|-------|-------------|-------------|
| `patient` | social_security_number (VARCHAR 15) | Nom, prénom, date naissance, tel, email, adresse |
| `doctor` | rpps (VARCHAR 11) | Nom, prénom, spécialité, email, password_hash, active |
| `pharmacist` | rpps (VARCHAR 11) | Nom, prénom, tel, email, password_hash |
| `medicine` | id (INTEGER) | Nom, forme, dosage, active |
| `prescription` | id (INTEGER) | Numéro unique, SSN patient, RPPS médecin, dates, statut, QR data |
| `prescription_item` | id (INTEGER) | Liens prescription-médicament, dosage, quantités |
| `dispensation` | id (INTEGER) | Liens prescription-pharmacien, date, type |
| `dispensation_item` | id (INTEGER) | Liens dispensation-prescription_item, quantité |

**Relations :**
- Patient 1--* Prescription
- Doctor 1--* Prescription
- Prescription 1--* PrescriptionItem
- PrescriptionItem *--1 Medicine
- Prescription 1--* Dispensation
- Dispensation *--1 Pharmacist

---

## 📋 Modèle métier (classes Model)

### Classes principales
- **Patient** : `socialSecurityNumber` (PK String), lastName, firstName, birthDate, phone, email, address
- **Doctor** : `rpps` (PK String), lastName, firstName, specialty, phone, email, passwordHash, active, inactivationReason
- **Pharmacist** : `rpps` (PK String), lastName, firstName, phone, email, passwordHash
- **Medicine** : `id` (PK Long), name, form, dosage, active
- **Prescription** : `id` (PK Long), `number` (unique String), patientSSN, doctorRpps, issueDate, expirationDate, status, globalComment, qrCodeData
- **PrescriptionItem** : `id` (PK Long), prescriptionId, medicineId, dosageInstructions, frequency, duration, prescribedQuantity, dispensedQuantity, specificComment
- **Dispensation** : `id` (PK Long), prescriptionId, pharmacistRpps, dispensationDate, type, comment
- **DispensationItem** : `id` (PK Long), dispensationId, prescriptionItemId, dispensedQuantity

### Enums
- **PrescriptionStatus** : ACTIVE, IN_PROGRESS, PARTIALLY_DISPENSED, DISPENSED, EXPIRED, CANCELLED
- **DispensationType** : COMPLETE, PARTIAL
- **InactivationReason** : DECEASED, REMOVED, RETIRED, SUSPENDED

---

## ✅ Statut de développement (à mettre à jour)

### ✅ BASE DE DONNÉES SQLITE CRÉÉE
**Base de données locale** - Aucun serveur nécessaire!

**Fichiers dans `/database/` :**
- `mediqrdatabase.sql` - Schéma SQLite complet
- `02_data_test.sql` - Données de test
- `README.md` - Documentation

**Localisation :** `data/mediqr.db` (créé automatiquement au premier démarrage)

**Tables :** patient, doctor, pharmacist, medicine, prescription, prescription_item, dispensation, dispensation_item, audit_log

---

### Branche `adem` (Adem) - En développement

#### ✅ JOUR 1 COMPLETÉ
- [x] **DatabaseConnection** - Singleton pour connexion JDBC
- [x] **PatientRepository** 
  - [x] `findBySSN(String ssn)` → Patient
  - [x] `exists(String ssn)` → boolean
  - [x] CRUD complet (save, update, delete, findAll)
  - [x] `searchByName(String query)`
- [x] **Patient model** - Classe complète avec getters/setters
- [x] **PatientRepositoryTest** - Tests de validation

**📢 COMMUNICATION : Prévenir Elias que `patientExists()` est disponible !**

---

#### ✅ JOUR 2 COMPLETÉ
- [x] **PatientService**
  - [x] `getPatientBySSN(String ssn)` → Patient (INTERFACE ELIAS)
  - [x] `patientExists(String ssn)` → boolean (INTERFACE ELIAS)
  - [x] `createPatient(Patient p)` avec validation complète
  - [x] `updatePatient(Patient p)` avec validation
  - [x] `deletePatient(String ssn)`
  - [x] `getAllPatients()`
  - [x] `searchPatients(String query)`
  - [x] Validation : SSN (15 chiffres), email, téléphone français
  - [x] Validation : nom/prénom obligatoires, date de naissance
- [x] **PatientServiceTest** - Tests de validation

**📢 COMMUNICATION : Elias peut maintenant utiliser toutes les interfaces !**

#### Priorité 1 : CRITIQUE 🔴 (Bloquant pour Elias)
- [x] **PatientRepository** (JOUR 1 ✅)
- [x] **PatientService** (JOUR 2 ✅)
  
- [ ] **PatientService**
  - [ ] `getPatientBySSN(String ssn)` → Patient (INTERFACE ELIAS)
  - [ ] `patientExists(String ssn)` → boolean (INTERFACE ELIAS)
  - [ ] `createPatient(Patient p)` avec validation
  - [ ] `updatePatient(Patient p)` avec validation
  - [ ] `deletePatient(String ssn)`
  - [ ] `getAllPatients()`
  - [ ] `searchPatients(String query)`
  - Validation : SSN format français (15 chiffres), email, téléphone

- [ ] **PatientController + Vue liste**
  - [ ] TableView des patients
  - [ ] Boutons : Nouveau, Modifier, Supprimer
  - [ ] Barre de recherche

#### Priorité 2 : IMPORTANT 🟡
- [ ] **PatientFormController + Vue formulaire**
  - [ ] Champs : SSN, Nom, Prénom, Date naissance, Téléphone, Email, Adresse
  - [ ] Validation temps réel (bordures rouges si invalide)
  - [ ] Mode Création vs Édition

- [ ] **QRCodeService**
  - [ ] `generateQRCode(Prescription prescription)` → Image
  - [ ] `generateData(Prescription prescription)` → String (format JSON/texte)
  - [ ] `decodeQRCode(String qrData)` → Prescription info (INTERFACE ELIAS)
  - Format QR : numéro prescription + RPPS médecin + SSN patient

#### Priorité 3 : MOYEN 🟢
- [ ] **ScanController + Vue scan**
  - [ ] Intégration webcam (librairie webcam)
  - [ ] Scan depuis fichier image
  - [ ] Interface : bouton Scanner + zone aperçu

- [ ] **AuditService**
  - [ ] Table `audit_log` : id, timestamp, user_id, action, entity_type, entity_id, details
  - [ ] `logPatientCreated(Patient p)`
  - [ ] `logPatientUpdated(Patient p)`
  - [ ] `logPatientDeleted(String ssn)`
  - [ ] `logPrescriptionViewed(Prescription p)` (INTERFACE ELIAS)
  - [ ] `logLogin(User u)` / `logLogout(User u)`
  - [ ] `logQRCodeScanned(String data)`

- [ ] **Polissage**
  - [ ] Messages d'erreur utilisateur
  - [ ] Validation SSN : supprimer espaces avant stockage
  - [ ] Logger (pas de System.out.println)

### Branche `main` (Elias) - En développement
- Gestion des prescriptions (formulaire, liste, détails)
- Intégration avec les services de Adem

---

## 🔄 Workflow Git

```
main (Elias travaille ici)
  ↑
  | merge après validation
  |
adem (Adem travaille ici)
```

**Procédure de merge :**
1. Adem termine et teste sa branche
2. Adem informe Elias que les interfaces sont prêtes
3. Elias teste l'intégration
4. Merge de `adem` vers `main` après accord mutuel

---

## 📝 Spécifications techniques importantes

### Validation SSN (Numéro Sécurité Sociale)
- Format français : 15 chiffres
- Supprimer les espaces avant stockage
- Pattern : `^[0-9]{15}$`

### Format données QR Code
```
MEDIQR|{prescription_number}|{doctor_rpps}|{patient_ssn}|{timestamp}
```

### Exigences tests unitaires
- Couverture > 80% sur le package `model`
- Utiliser JUnit 5 + Mockito
- Tests en mémoire (H2) ou mocks pour repository

### Multithreading
- Les opérations BDD doivent être en arrière-plan (Task/Service JavaFX)
- Interface UI toujours réactive
- Scanner QR en temps réel (thread séparé)

---

## 🚨 Points d'attention

1. **SSN est la clé primaire de Patient** (pas d'ID auto-généré)
2. **Email des Doctor/Pharmacist est unique**
3. **Les prescriptions ont un numéro unique** généré automatiquement
4. **Un patient peut avoir plusieurs prescriptions**
5. **Une prescription peut avoir plusieurs dispensation (partielles)**
6. **Concurrence** : tables différentes = pas de conflits directs

---

## 📚 Fichiers de référence dans le projet

| Fichier | Description |
|---------|-------------|
| `enonce-projet-2025-2026.pdf` | Énoncé complet + grille d'évaluation |
| `modele diagram` | Diagramme de classes PlantUML |
| `diagramme complet` | SVG architecture complète |
| `database shema` | Schéma BDD PlantUML |
| `image.png` | Diagramme cas d'utilisation |
| `PLAN_ADEM.md` | Plan détaillé de travail pour Adem |
| `KIMI_CONTEXT.md` | **Ce fichier** |

---

## 🎯 Checklist avant intervention

Quand l'utilisateur demande de l'aide, vérifier :
- [ ] Sur quelle branche travaille-t-on ? (`adem` ou `main`)
- [ ] Quelle est la priorité actuelle ? (🔴🟡🟢)
- [ ] Est-ce que ça bloque l'autre membre de l'équipe ?
- [ ] Les interfaces entre Adem/Elias sont-elles respectées ?

---

## 💬 Communication équipe

| Moment | Action |
|--------|--------|
| Fin Jour 1 (Adem) | Prévenir Elias : PatientRepository prêt |
| Fin Jour 2 (Adem) | Prévenir Elias : `patientExists()` disponible |
| Fin Semaine 1 | Elias teste avec prescriptions |
| Fin Semaine 2 | Test ensemble avant merge |

---

**Dernière mise à jour :** 2026-04-11
**Changement majeur :** ✅ Migration MySQL → **SQLite** (plus simple pour le projet!)
**Prochaine action attendue :** 
1. ✅ Base de données SQLite créée
2. ✅ PatientRepository (Jour 1) - TERMINÉ
3. ✅ PatientService (Jour 2) - TERMINÉ
4. 🔄 PatientController + UI Liste (Jour 3-4) - Interface JavaFX
