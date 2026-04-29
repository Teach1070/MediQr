# 📋 Plan de Répartition du Travail - MediQR

> **Documents associés :**
> - Plan Adem détaillé : PLAN_ADEM.md
> - Plan Elias détaillé : PLAN_ELIAS.md
> - Use cases supplémentaires : USE_CASES_SUPPLEMENTAIRES.md

---

## Équipe
- **Adem** -> Branche `adem` -> Voir PLAN_ADEM.md
- **Elias** -> Branche `elias` -> Voir PLAN_ELIAS.md
- **Main** -> Intégration stable

---

## Par Où Commencer ?

### Adem (Semaine 1)
1. Jour 1 : PatientRepository
2. Jour 2 : PatientService
3. Jour 3-5 : PatientController + UI

**⚠️ Elias attend patientExists() pour créer des prescriptions !**

### Elias (Semaine 1)
1. Jour 1 : PrescriptionRepository
2. Jour 2 : PrescriptionItemRepository
3. Jour 3 : PrescriptionService
4. Jour 4-5 : Formulaire Prescription UI

**⚠️ Attends que Adem pousse patientExists() !**

---

## 🖥️ État Réel des Vues

### Vue fonctionnelle
| Vue | Statut | Détail |
|-----|--------|--------|
| **Patient** | ✅ Fonctionnelle | CRUD complet (liste, création, édition, suppression, consultation, recherche) |

### Vues "coquilles vides" (présentes mais non fonctionnelles)
| Vue | Statut | Détail |
|-----|--------|--------|
| **Doctor** | ❌ Vide | Fichiers FXML + Controller existent mais sans logique métier |
| **Pharmacist** | ❌ Vide | Fichiers FXML + Controller existent mais sans logique métier |
| **Medicine** | ❌ Vide | Fichiers FXML + Controller existents mais sans logique métier |
| **Dashboard** | ❌ Vide | Fichiers FXML + Controller existent mais sans données réelles |

### Login / Gestion de rôles
| Fonctionnalité | Statut | Détail |
|----------------|--------|--------|
| **Écran de login** | ✅ Fonctionnel | AuthService + LoginView + redirection par rôle |
| **Gestion de rôles** | ✅ Fonctionnelle | DOCTOR → PatientView, PHARMACIST → ScanView, PATIENT → lookup NISS |
| **Sécurité par session** | ✅ Fonctionnelle | SessionManager thread-safe, logout dans MenuBar |

> L'application démarre sur l'écran de login. Les patients peuvent aussi accéder à leurs ordonnances sans mot de passe via leur numéro de sécurité sociale.

---

## Répartition des Use Cases

### Adem - Module Patient + QR Code + Audit

| # | Use Case | Priorité | Statut réel |
|---|----------|----------|-------------|
| 1 | Créer un dossier patient | Haute | ✅ Terminé |
| 2 | Ajouter/Supprimer un patient | Haute | ✅ Terminé |
| 3 | Consulter un dossier patient | Haute | ✅ Terminé |
| 4 | Générer un code QR | Moyenne | ✅ Terminé |
| 5 | Scanner le QR code | Moyenne | ✅ Terminé |
| 6 | Journal d'audit | Moyenne | ✅ Terminé |
| 7 | **Système de login** | **Haute** | ✅ **Terminé** |

**Interface pour Elias :**
- getPatientBySSN() : Retourne un patient ✅
- patientExists() : Vérifie existence ✅
- SessionManager.getCurrentUser() : Retourne l'utilisateur connecté ✅

### Elias - Module Prescription + Validation

| # | Use Case | Priorité |
|---|----------|----------|
| 1 | Faire des prescriptions | Haute |
| 2 | Consulter la prescription | Haute |
| 3 | Voir historique prescription | Moyenne |
| 4 | Vérifier/Valider prescription | Haute |
| 5 | Dispensation médicaments | Basse |
| 6 | Vérification authenticité médecin | Haute |

**Interface pour Adem :**
- getPatientHistory() : Historique prescriptions
- getPrescriptionByNumber() : Recherche par numéro

---

## Planning Réel

### Planning théorique (2 semaines)

| Semaine | Adem | Elias | Sync |
|---------|------|-------|------|
| S1 | Patient CRUD + UI | Prescription CRUD + UI | Fin S1 : Test intégration |
| S2 | QR Code + Audit | Validation + Anti-fraude | Fin S2 : Merge vers main |

### Planning réel constaté

| Semaine | Adem | Elias | Constats |
|---------|------|-------|----------|
| S1 | ✅ Patient CRUD + UI | — | Terminé dans les temps |
| S2 | ✅ QR Code + Scan<br>⏳ Audit reste à faire | — | QR Code et Scan terminés, Audit en attente |
| **S3** | **Login core (Adem)** ✅<br>PasswordHasher, AuthService, SessionManager<br>LoginView, PatientLookupView<br>MenuBar + logout, redirections rôles<br><br>**Intégration login (Elias)** ✅<br>Remplacer RPPS hardcodé par SessionManager<br>Ajouter role guards dans PrescriptionFormController<br>Guards PHARMACIST dans ScanController + audit | — | Intégration login terminée par Elias (S3 J1-2). Reste tests finaux + merge |

---

## Règles pour Éviter les Conflits

### 1. Fichiers à ne PAS modifier sans prévenir
- DatabaseConnection.java - Configuration DB commune
- Main.java - Point d'entrée
- pom.xml - Dépendances Maven

### 2. Communication obligatoire si :
- Modification d'un modèle existant
- Ajout de méthode publique dans un service
- Changement de structure de table DB
- Modification du pom.xml

---

## Workflow Git

### Quotidien
```
1. Récupérer dernières modifs de main
2. Travailler sur sa branche
3. Commit avec message clair
4. Push sur sa branche
```

### Merge vers main (quand feature prête)
- Via GitLab : Create Merge Request
- Ou manuellement après accord

---

## Points d'Intégration

### Modèles partagés
- Patient.java - Adem écrit, Elias lit
- Prescription.java - Elias écrit
- PrescriptionItem.java - Elias écrit
- Medicine.java - Lecture seule

### Dépendance clé S1
```
Adem (Jour 2) --patientExists()--> Elias (Jour 3+)
```

### Dépendance clé S3 (Login)
```
Adem (S3 J1-2) --AuthService + SessionManager--> Elias (S3 J1-2)
```
> Elias NE PEUT PAS commencer l'intégration login dans PrescriptionFormController et ScanController tant que Adem n'a pas poussé `AuthService` et `SessionManager`.

---

## Checklist avant Merge

- [ ] Code compile sans erreur
- [ ] Tests unitaires passent
- [ ] Pas de conflits avec main
- [ ] Feature testée manuellement
- [ ] L'autre personne est prévenue

---

**Version : 1.1 - Date : 22/04/2026**
