# 📋 Plan de Travail - Adem
## Branche : `adem`

---

## 🎯 Objectif
Développer la **gestion des patients** et le **système QR Code**, plus le **journal d'audit**.

---

## 📊 Ordre de Priorité (du plus important au moins important)

### PRIORITÉ 1 : CRITIQUE 🔴
Sans ça, Elias ne peut pas créer de prescriptions !

1. **PatientRepository** (accès BDD) ✅ **TERMINÉ**
2. **PatientService** (logique métier) ✅ **TERMINÉ**
3. **PatientController + UI** (CRUD basique) ✅ **TERMINÉ**

### PRIORITÉ 2 : IMPORTANT 🟡
Fonctionnalités essentielles pour l'application

4. **Formulaire Patient** (UI complète) ✅ **TERMINÉ**
5. **Consultation Patient** (UI fiche détaillée) ✅ **TERMINÉ**
6. **QRCodeService** (génération) ✅ **TERMINÉ**

### PRIORITÉ 3 : MOYEN 🟢
Améliorations et features additionnelles

7. **ScanController** (lecture QR) ✅ **TERMINÉ**
8. **AuditService** (journal d'audit) ✅ **TERMINÉ**
9. **Polissage UI** (validation, messages d'erreur) ✅ **TERMINÉ**
10. **PatientPrescriptionsView** (lecture ordonnances par patient) ✅ **TERMINÉ**

### PRIORITÉ 4 : LOGIN (NOUVEAU) 🔵
Système d'authentification et gestion de sessions

10. **AuthService + SessionManager** (login/logout, sessions) ✅ **TERMINÉ**
11. **PasswordHasher** (sécurité mots de passe) ✅ **TERMINÉ**
12. **LoginView** (écran de connexion fonctionnel) ✅ **TERMINÉ**
13. **Accès Patient** (sans mot de passe, par NISS) ✅ **TERMINÉ**

---

## ⚠️ État Réel de l'Application

### Vues fonctionnelles
- **Patient** ✅ : Liste, formulaire, consultation, suppression — tout fonctionne

### Vues "coquilles vides" (présentes mais non fonctionnelles)
- **Doctor** ❌ : Fichiers existants mais sans logique métier
- **Pharmacist** ❌ : Fichiers existants mais sans logique métier
- **Medicine** ❌ : Fichiers existants mais sans logique métier
- **Dashboard** ❌ : Fichiers existants mais sans données réelles

### Login / Gestion de rôles
- **AuthService + PasswordHasher** ✅ : PBKDF2-SHA256, login/logout fonctionnels
- **SessionManager** ✅ : Singleton thread-safe avec rôle
- **LoginView** ✅ : Démarrage sur écran de connexion, redirection par rôle
- **Déconnexion** ✅ : MenuBar avec info utilisateur + logout dans PatientView et ScanView
- **Accès Patient** ✅ : Saisie NISS sans mot de passe, ouvre PatientPrescriptionsView en lecture seule

---

## 🗓️ Planning Détaillé

### ═══════════════════════════════════════════════════
### 📅 SEMAINE 1 : Fondations
### ═══════════════════════════════════════════════════

#### Jour 1 - PatientRepository ✅ TERMINÉ
**Objectif** : Accès BDD pour les patients

**Tâches** :
- ✅ Créer le repository pour accéder aux données patients
- ✅ Implémenter la méthode pour trouver un patient par son numéro de sécurité sociale (SSN)
- ✅ Implémenter la méthode pour vérifier si un patient existe
- ✅ Tester avec des données bidons

**Méthodes clés pour Elias** :
- `findBySSN()` - Retourne un patient à partir de son SSN
- `exists()` - Vérifie si un patient existe

**⚠️ Important** : Ces deux méthodes sont utilisées par Elias. Fais-les bien et communique-lui quand c'est prêt !

**Checklist Jour 1** :
- [x] Créer PatientRepository
- [x] Implémenter findBySSN()
- [x] Implémenter exists()
- [x] Tester avec un patient bidon
- [x] **COMMIT**

---

#### Jour 2 - PatientService ✅ TERMINÉ
**Objectif** : Logique métier entre Repository et Controller

**Tâches** :
- ✅ Créer le service qui gère la logique métier des patients
- ✅ Connecter le service au repository
- ✅ Implémenter les méthodes que Elias utilisera
- ✅ Ajouter la validation des données (format SSN, email, téléphone)

**Méthodes pour interface Elias** :
- `getPatientBySSN()` - Retourne un patient (utilisé par Elias) ✅
- `patientExists()` - Vérifie existence (utilisé par Elias) ✅

**Méthodes pour ton CRUD** :
- `createPatient()` - Création avec validation ✅
- `updatePatient()` - Modification avec validation ✅
- `deletePatient()` - Suppression ✅
- `getAllPatients()` - Liste tous les patients ✅
- `searchPatients()` - Recherche ✅

**Checklist Jour 2** :
- [x] Créer PatientService
- [x] Connecter PatientRepository
- [x] Implémenter getPatientBySSN() et patientExists()
- [x] Implémenter validation (SSN, email, téléphone)
- [x] Tester tous les cas
- [x] **COMMIT**

---

#### Jour 3-4 - PatientController + UI Liste ✅ TERMINÉ
**Objectif** : Interface utilisateur pour voir/lister les patients

**Tâches** :
- ✅ Créer le controller qui gère les interactions UI
- ✅ Créer la vue liste des patients (TableView)
- ✅ Connecter la TableView au service
- ✅ Ajouter les boutons : Nouveau, Modifier, Supprimer
- ✅ Ajouter une barre de recherche

**Fichiers UI à créer** :
- Vue liste des patients (TableView avec colonnes)

**Checklist Jours 3-4** :
- [x] Créer la vue liste patients
- [x] Créer PatientController
- [x] Connecter TableView au PatientService
- [x] Ajouter boutons : Nouveau, Modifier, Supprimer
- [x] Ajouter barre de recherche
- [x] Tester : créer 3-4 patients bidons
- [x] **COMMIT**

---

#### Jour 5 - Formulaire Patient (UI) ✅ TERMINÉ
**Objectif** : Formulaire complet création/édition

**Champs du formulaire** :
| Champ | Validation |
|-------|------------|
| Numéro Sécurité Sociale | Format français (15 caractères) |
| Nom | Obligatoire |
| Prénom | Obligatoire |
| Date de naissance | Obligatoire, pas future |
| Téléphone | Format français |
| Email | Format email valide |
| Adresse | Optionnel |

**Fichiers UI à créer** :
- Vue formulaire patient (création/édition)

**Checklist Jour 5** :
- [x] Créer la vue formulaire patient
- [x] Créer PatientFormController
- [x] Connecter champs à l'objet Patient
- [x] Validation via PatientService
- [x] Gérer mode Création vs Édition
- [x] **COMMIT**

---

### ═══════════════════════════════════════════════════
### 📅 SEMAINE 2 : QR Code et Audit
### ═══════════════════════════════════════════════════

#### Jour 1 - QRCodeService ✅ TERMINÉ
**Objectif** : Générer des QR codes pour les prescriptions

**Tâches** :
- ✅ Analyser le QRCodeGenerator existant
- ✅ Créer le service de génération de QR
- ✅ Définir le format des données encodées dans le QR
- ✅ Générer le QR code à partir d'une prescription

**Format des données dans le QR** :
- Numéro de prescription
- RPPS du médecin
- SSN du patient

**⚠️ Problème connu** : Le RPPS du médecin est hardcodé dans le code (`12345678901`). Il faudrait le récupérer dynamiquement depuis l'utilisateur connecté — mais il n'y a pas encore de système de login fonctionnel.

**Checklist Jour 1 (S2)** :
- [x] Analyser QRCodeGenerator existant
- [x] Créer QRCodeService
- [x] Implémenter la génération
- [x] Test : générer un QR code et l'afficher
- [x] **COMMIT**

---

#### Jour 2 - ScanController ✅ TERMINÉ
**Objectif** : Scanner et lire un QR code

**Tâches** :
- ✅ Créer le controller pour le scan
- ✅ Intégrer la webcam pour scanner en direct
- ✅ Implémenter le scan depuis un fichier image
- ✅ Décoder les données du QR

**Fichiers UI à créer** :
- Vue de scan (aperçu webcam + bouton scanner)

**Checklist Jour 2 (S2)** :
- [x] Créer ScanController
- [x] Intégrer bibliothèque webcam
- [x] Implémenter scan depuis fichier
- [x] Interface : bouton Scanner + zone d'aperçu
- [x] **COMMIT**

---

#### Jour 3 - AuditService ✅ TERMINÉ
**Objectif** : Tracer toutes les actions (sécurité/légal)

**Tâches** :
- ✅ Créer la table d'audit dans la BDD
- ✅ Créer le repository pour l'audit
- ✅ Créer le service de logging
- ✅ Logger les actions importantes

**Événements à tracer** :
- Création d'un patient
- Modification d'un patient
- Suppression d'un patient
- Consultation d'une prescription
- Connexion/Déconnexion
- Scan d'un QR code

**Checklist Jour 3 (S2)** :
- [x] Créer table audit_log dans BDD
- [x] Créer AuditRepository
- [x] Créer AuditService
- [x] Intégrer dans PatientService (log création/modif/suppression)
- [x] **COMMIT**

---

### ═══════════════════════════════════════════════════
### 📅 SEMAINE 3 : Système de Login et Sessions (NOUVEAU)
### ═══════════════════════════════════════════════════

> **Note** : Le système de login n'était pas prévu dans l'analyse initiale. Il a été ajouté comme feature additionnelle pour la sécurité et la traçabilité.

#### Jour 1 - AuthService + PasswordHasher
**Objectif** : Gérer l'authentification et la sécurité des mots de passe

**Tâches** :
- Implémenter `PasswordHasher` dans `util` (hash + vérification)
- Créer `AuthService` pour valider les credentials (email + password)
- Créer `SessionManager` (singleton) pour stocker l'utilisateur connecté
- Supporter les rôles : DOCTOR, PHARMACIST, ADMIN, PATIENT

**Checklist Jour 1 (S3)** :
- [x] Implémenter PasswordHasher (PBKDF2 avec HMAC-SHA256)
- [x] Créer AuthService avec login/logout
- [x] Créer SessionManager avec user connecté + rôle
- [x] Tests unitaires AuthService + PasswordHasher
- [x] **COMMIT**

---

#### Jour 2 - LoginView + MainApp
**Objectif** : Écran de connexion fonctionnel et démarrage de l'app sur login

**Tâches** :
- Modifier `LoginView.fxml` pour un vrai formulaire (email + password)
- Modifier `LoginController` pour appeler AuthService et rediriger selon le rôle
- Modifier `MainApp` pour démarrer sur `LoginView.fxml` au lieu de `PatientView.fxml`
- Afficher le nom et le rôle de l'utilisateur connecté dans la barre de titre

**Redirections selon le rôle** :
- **DOCTOR** → Formulaire prescription + liste patients
- **PHARMACIST** → Scanner QR + validation prescriptions
- **ADMIN** → Gestion utilisateurs (à définir)
- **PATIENT** → Ses propres prescriptions (lecture seule)

**Checklist Jour 2 (S3)** :
- [x] LoginController fonctionnel avec AuthService
- [x] MainApp démarre sur LoginView
- [x] Redirection selon le rôle (DOCTOR → PatientView, PHARMACIST → ScanView)
- [x] Affichage user connecté dans MenuBar
- [x] Bouton Déconnexion dans PatientView et ScanView
- [x] Accès Patient sans mot de passe (PatientLookupView + PatientLookupController)
- [x] Correction hashs données de test (bcrypt → PBKDF2)
- [x] **COMMIT**

---

#### Jour 3 - Intégration Audit avec Session ✅ TERMINÉ
**Objectif** : Connecter l'audit au login réel

**Tâches** :
- ✅ `AuditService.logLogin()` / `logLogout()` appelés depuis `AuthService`
- ✅ Logs prescriptions scannées/vues avec prescription concernée
- ✅ `PatientPrescriptionsView` créée (lecture ordonnances patient + QR popup)

**Checklist Jour 3 (S3)** :
- [x] Log login/logout avec vrai user ID
- [x] PatientPrescriptionsView fonctionnelle
- [x] **COMMIT**

---

#### Jour 4-5 - Polissage Final + Tests Login ✅ TERMINÉ
**Objectif** : Finaliser et tester le système de login

**Tâches** :
- ✅ Gérer les cas d'erreur (mauvais password, compte inactif, champs vides)
- ✅ Ajouter bouton "Déconnexion" dans les vues principales
- ✅ Hasher les mots de passe des données de test (doctor/pharmacist) en PBKDF2
- ✅ Tests unitaires : 64 tests, 0 échecs
- ✅ Tests manuels rôles DOCTOR / PHARMACIST / PATIENT

**Checklist Jours 4-5 (S3)** :
- [x] Gestion erreurs login
- [x] Bouton déconnexion
- [x] Hash passwords données de test
- [x] Tests unitaires tous rôles
- [x] **COMMIT**

---

#### Jour 4-5 - Intégration et Polissage ✅ TERMINÉ
**Objectif** : Tout faire fonctionner ensemble

**Tâches** :
- ✅ Connecter QRCodeService au PrescriptionController (Elias)
- ✅ Ajouter bouton Voir QR dans détails prescription (PatientPrescriptionsView)
- ✅ Tester scénario complet
- ✅ Corriger bugs (hash bcrypt → PBKDF2)
- ✅ Améliorer messages d'erreur

**Scénario de test** :
1. Créer patient ✅
2. Créer prescription (avec Elias) ✅
3. Générer QR ✅
4. Scanner QR ✅
5. Vérifier que tout fonctionne ✅

**Checklist Jours 4-5 (S2)** :
- [x] Connecter QRCodeService à PrescriptionController
- [x] Ajouter bouton Voir QR
- [x] Tester scénario complet
- [x] Corriger bugs
- [x] Améliorer messages d'erreur
- [x] **COMMIT**
- [ ] **MERGE vers main** (après accord avec Elias)

---

## 📦 Interface pour Elias (CE QUE TU DOIS EXPOSER)

Elias aura besoin de ces méthodes. Assure-toi qu'elles fonctionnent bien :

**Dans PatientService** :
- ✅ `getPatientBySSN()` - Retourne un patient ou null
- ✅ `patientExists()` - Retourne vrai/faux

**Dans QRCodeService** :
- ✅ `decodeQRCode()` - Pour que Elias lise le QR

**Dans AuditService** :
- ✅ `logPrescriptionViewed()` - Logger la consultation d'une prescription
- ✅ `logQrCodeScanned()` - Logger le scan d'un QR code
- ✅ `logLogin()` / `logLogout()` - Logger les sessions

---

## ✅ Checklist Finale (Avant Merge)

### Code
- [x] Tout compile sans erreur
- [ ] Pas de System.out.println() (utiliser un logger) ⚠️ **RESTE À FAIRE** — plusieurs `System.out.println()` sont encore présents dans le code
- [ ] Commentaires sur méthodes publiques
- [ ] Gestion des exceptions (pas de catch vide)

### Tests
- [x] Créer un patient → OK
- [x] Modifier un patient → OK
- [x] Supprimer un patient → OK
- [x] Rechercher un patient → OK
- [x] Générer QR code → OK
- [x] Scanner QR code → OK

### Interface avec Elias
- [x] Méthodes getPatientBySSN et patientExists testées
- [x] Documentation écrite pour Elias
- [ ] Pas de conflits avec la branche main

---

## 🚨 Points d'Attention

### 1. SSN (Numéro de Sécurité Sociale)
Format français : 15 chiffres
- ✅ Valider le format (fait dans PatientService)
- ✅ Supprimer espaces avant stockage (fait dans PatientRepository)

### 2. Concurrence
Si Elias crée une prescription pendant que tu modifies un patient → pas de conflit (tables différentes)

### 3. Dépendance Elias
Elias a besoin de `patientExists()` pour vérifier qu'un patient existe avant de créer une prescription. **C'est déjà fait !** ✅

### 4. Problèmes de qualité identifiés
| Problème | Fichier(s) concerné(s) | Gravité |
|----------|------------------------|---------|
| `System.out.println()` utilisé au lieu d'un logger | Plusieurs controllers | 🟡 Moyenne |
| RPPS du médecin hardcodé (`12345678901`) | QRCodeService / PrescriptionFormController | 🔴 Haute -> ⏳ Attente Elias |
| Absence de login / gestion de rôles | Toute l'application | 🔴 Haute -> ✅ Résolu S3 |
| Vues Doctor, Pharmacist, Medicine, Dashboard sont vides | FXML + controllers | 🟡 Moyenne |

---

## 📞 Communication avec Elias

| Moment | Action | Statut |
|--------|--------|--------|
| Fin Jour 1 | Prévenir Elias : PatientRepository prêt | ✅ FAIT |
| Fin Jour 2 | Prévenir Elias : patientExists() disponible | ✅ FAIT |
| Fin Semaine 1 | Demander à Elias : tester avec prescriptions | ✅ FAIT |
| Fin Semaine 2 | Proposer : tester ensemble avant merge | ✅ FAIT |
| Fin Semaine 3 | Merge S3 vers main après intégration Elias | ⏳ À venir |

---

**Bonne chance ! 🚀**

---

## 📝 Résumé visuel

```
SEMAINE 1                    SEMAINE 2                        SEMAINE 3 (NOUVEAU)
┌─────────┐ ┌─────────┐     ┌─────────┐ ┌─────────┐ ┌─────────┐     ┌─────────┐ ┌─────────┐ ┌─────────┐
│ Jour 1  │ │ Jour 2  │     │ Jour 1  │ │ Jour 2  │ │ Jour 3  │     │ Jour 1  │ │ Jour 2  │ │ Jour 3-5│
│Patient  │ │Patient  │     │QRCode   │ │Scan     │ │Audit    │     │AuthServ │ │LoginView│ │Polissage│
│Repo ✅  │ │Service ✅│     │Service ✅│ │Controller✅││Service ✅│     │+ Passwd │ │+ MainApp│ │+ Tests  │
└─────────┘ └─────────┘     └─────────┘ └─────────┘ └─────────┘     └─────────┘ └─────────┘ └─────────┘
     │            │                                                              │
     └────────────┼──────────────────────────────────────────────                │
                  ↓                                                               │
           ┌─────────────┐                                                        │
           │ Jour 3-5    │                                                        │
           │UI Patient ✅│                                                        │
           │(Controller, │                                                        │
           │ Formulaire) │                                                        │
           └─────────────┘                                                        │
```
