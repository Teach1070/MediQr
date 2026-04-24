# 📋 Plan de Travail - Elias
## Branche : `elias`

---

## 🎯 Objectif
Développer la **gestion des prescriptions**, la **validation**, et la **vérification d'authenticité médecin** (anti-fraude).

---

## ⚠️ IMPORTANT : Dépendance envers Adem

Adem développe le **PatientService**. Tu as besoin de ses méthodes :

**Méthodes dont tu as besoin** :
- `getPatientBySSN()` - Pour récupérer un patient
- `patientExists()` - Pour vérifier qu'un patient existe avant création prescription

**Action** : Dès que Adem te dit que c'est prêt, pull sa branche et teste !

---

## 📊 Ordre de Priorité

### PRIORITÉ 1 : CRITIQUE 🔴
Sans ça, pas de prescriptions possibles !

1. **PrescriptionRepository** (accès BDD)
2. **PrescriptionItemRepository** (lignes de prescription)
3. **PrescriptionService** (logique métier)

### PRIORITÉ 2 : IMPORTANT 🟡
Fonctionnalités essentielles pour l'application

4. **Formulaire Prescription** (UI complète)
5. **PrescriptionDetailsController** (consultation)
6. **Historique prescriptions**
7. **DoctorVerificationService** (anti-fraude)

### PRIORITÉ 3 : MOYEN 🟢
Améliorations et features additionnelles

8. **PrescriptionValidator** (validation métier) ✅ **TERMINÉ**
9. **Dispensation** (livraison médicaments)
10. **Alertes et notifications**

### PRIORITÉ 4 : LOGIN (NOUVEAU) 🔵
Intégration du système de login dans les modules prescriptions

11. **Récupération user connecté** dans PrescriptionFormController
12. **Récupération user connecté** dans ScanController
13. **Guards d'accès** selon le rôle (seul un DOCTOR peut créer une prescription, seul un PHARMACIST peut scanner)

---

## 🗓️ Planning Détaillé

### ═══════════════════════════════════════════════════
### 📅 SEMAINE 1 : Fondations Prescriptions
### ═══════════════════════════════════════════════════

#### Jour 1 - PrescriptionRepository
**Objectif** : Accès BDD pour les prescriptions

**Tâches** :
- Créer le repository pour accéder aux prescriptions
- Implémenter le CRUD de base
- Implémenter les recherches par patient et par médecin
- Implémenter les vérifications nécessaires à la validation

**Méthodes clés** :
- `save()` et `update()` - CRUD
- `findByNumber()` - Recherche par numéro unique
- `findByPatientSSN()` - Pour l'historique d'un patient
- `findByDoctorRpps()` - Pour les prescriptions d'un médecin
- `isAlreadyDispensed()` - Pour vérifier si déjà délivrée

**Checklist Jour 1** :
- [x] Créer PrescriptionRepository
- [x] Implémenter save() et update()
- [x] Implémenter findByNumber()
- [x] Implémenter findByPatientSSN() (pour historique)
- [x] Tester avec données bidons
- [x] **COMMIT**

---

#### Jour 2 - PrescriptionItemRepository
**Objectif** : Gérer les lignes de prescription (médicaments)

**Tâches** :
- Créer le repository pour les items de prescription
- Une prescription contient plusieurs médicaments (items)
- Gérer le CRUD des items
- Gérer la relation entre prescription et ses items

**Checklist Jour 2** :
- [x] Créer PrescriptionItemRepository
- [x] Implémenter CRUD
- [x] Tester avec une prescription + 2-3 items
- [x] **COMMIT**

---

#### Jour 3 - PrescriptionService
**Objectif** : Logique métier entre Repository et Controller

**Tâches** :
- Créer le service qui gère la logique métier des prescriptions
- Connecter le service aux repositories
- Implémenter la création de prescription complète (prescription + items)
- Implémenter la récupération de l'historique patient
- Générer un numéro unique de prescription

**Méthodes clés** :
- `createPrescription()` - Création complète avec validation
- `getPatientHistory()` - Historique d'un patient (pour Adem)
- `getPrescriptionByNumber()` - Recherche par numéro
- Génération de numéro unique format : RX-2025-XXXXXX

**⚠️ Attention** : Tu dépends de PatientService d'Adem. Si pas prêt :
- Mock temporairement (skip la vérification patient)
- Ou attends qu'Adem pousse sa branche

**Checklist Jour 3** :
- [x] Créer PrescriptionService
- [x] Implémenter createPrescription()
- [x] Implémenter getPatientHistory()
- [x] Générer numéro unique de prescription
- [x] Tester création complète (prescription + items)
- [x] **COMMIT**

---

#### Jour 4-5 - Formulaire Prescription (UI)
**Objectif** : Interface pour créer une prescription

**Fichiers UI à créer** :
- Vue formulaire prescription
- Vue ligne de médicament (répétable)

**Champs du formulaire** :
| Champ | Description |
|-------|-------------|
| Patient | Liste déroulante ou recherche SSN |
| Médecin | Affichage (connecté en session) |
| Date émission | DatePicker (aujourd'hui par défaut) |
| Date expiration | DatePicker (+3 mois par défaut) |
| Commentaire | Zone de texte optionnelle |

**Tableau médicaments** (lignes dynamiques) :
- Médicament (liste déroulante)
- Posologie
- Fréquence
- Durée
- Quantité prescrite
- Commentaire spécifique
- Bouton supprimer la ligne

**Checklist Jours 4-5** :
- [x] Créer la vue formulaire prescription
- [x] Créer PrescriptionFormController
- [x] Gérer ajout/suppression de lignes médicaments
- [x] Calcul auto dates (émission vers expiration)
- [x] Validation (patient existe, au moins 1 médicament)
- [x] Test : créer 2-3 prescriptions
- [x] **COMMIT**

---

### ═══════════════════════════════════════════════════
### 📅 SEMAINE 2 : Validation et Anti-Fraude
### ═══════════════════════════════════════════════════

#### Jour 1 - PrescriptionDetailsController
**Objectif** : Voir les détails d'une prescription

**Tâches** :
- Créer le controller pour l'affichage des détails
- Créer la vue détails prescription
- Afficher toutes les informations (patient, médecin, dates, médicaments)
- Ajouter boutons d'action (Imprimer, Voir QR, Voir historique patient)

**Fichiers UI à créer** :
- Vue détails prescription

**Informations à afficher** :
- Numéro de prescription
- Patient (nom, prénom, SSN)
- Médecin (nom, RPPS)
- Dates (émission, expiration)
- Liste des médicaments avec détails
- Commentaire global

**Checklist Jour 1 (S2)** :
- [ ] Créer la vue détails prescription
- [ ] Créer PrescriptionDetailsController
- [ ] Afficher tous les champs
- [ ] Lister les médicaments
- [ ] Boutons d'action fonctionnels
- [ ] **COMMIT**

---

#### Jour 2 - DoctorVerificationService
**Objectif** : Vérifier qu'un médecin est authentique (anti-fraude)

**Tâches** :
- Créer le service de vérification des médecins
- Vérifier le format du RPPS (11 chiffres)
- Vérifier si le médecin existe dans la base
- Vérifier si le médecin est actif (pas suspendu/radié)
- Définir les statuts de vérification

**Statuts possibles** :
- **VALID** - Médecin OK
- **INACTIVE** - Médecin radié ou suspendu
- **UNKNOWN** - RPPS inconnu (fraude potentielle)
- **SUSPICIOUS** - Dans liste suspects (optionnel)

**Checklist Jour 2 (S2)** :
- [ ] Créer DoctorVerificationService
- [ ] Implémenter la vérification de format RPPS
- [ ] Implémenter la vérification d'existence
- [ ] Implémenter la vérification de statut actif
- [ ] Test : médecin valide, invalide, inconnu
- [ ] **COMMIT**

---

#### Jour 3 - PrescriptionValidator + UI Alertes
**Objectif** : Valider une prescription et afficher alertes au pharmacien

**Tâches** :
- Créer le validateur de prescription
- Définir les règles de validation
- Créer les niveaux d'alerte (CRITIQUE, AVERTISSEMENT)
- Créer l'UI des alertes pour le pharmacien
- Gérer le cas "accepter malgré les alertes"

**Règles de validation** :
1. Médecin valide (utilise DoctorVerificationService)
2. Prescription non expirée
3. Prescription pas déjà dispensée
4. Patient existe (utilise PatientService d'Adem)

**UI Alertes** (popup pour pharmacien) :
- Liste des alertes détectées
- Niveau de chaque alerte (critique/avertissement)
- Bouton Refuser
- Bouton Accepter malgré les risques (avec justification)

**Checklist Jour 3 (S2)** :
- [ ] Créer PrescriptionValidator
- [ ] Créer les classes Alert et ValidationResult
- [ ] Implémenter toutes les vérifications
- [ ] Créer UI popup alertes
- [ ] Gérer cas "accepter malgré tout"
- [ ] Enregistrer justification dans audit
- [ ] **COMMIT**

---

#### Jour 4 - Dispensation
**Objectif** : Gérer la livraison des médicaments

**Tâches** :
- Créer le repository pour les dispensations
- Créer le service de dispensation
- Gérer la dispensation totale (tous les médicaments)
- Gérer la dispensation partielle (certains médicaments seulement)
- Créer l'UI de dispensation

**Fichiers UI à créer** :
- Vue dispensation (sélection médicaments + quantités)

**Checklist Jour 4 (S2)** :
- [ ] Créer DispensationRepository
- [ ] Créer DispensationService
- [ ] Créer DispensationController
- [ ] UI dispensation (choix médicaments + quantités)
- [ ] Gérer dispensation partielle vs totale
- [ ] **COMMIT**

---

#### Jour 5 - Intégration Finale
**Objectif** : Tout connecter et tester

**Scénario de test complet** :
1. Créer patient (Adem)
2. Créer prescription (Elias)
3. Générer QR (Adem)
4. Scanner QR (Adem)
5. Valider prescription (Elias)
6. Vérifier alertes si médecin suspect
7. Dispenser médicaments

**Checklist Jour 5 (S2)** :
- [x] Tester scénario complet
- [x] Corriger bugs
- [x] Améliorer messages d'erreur
- [x] Vérifier audit log bien rempli
- [x] **COMMIT**

---

### ═══════════════════════════════════════════════════
### 📅 SEMAINE 3 : Intégration Login (NOUVEAU)
### ═══════════════════════════════════════════════════

> **Note** : Le système de login n'était pas prévu dans l'analyse initiale. Adem développe la partie authentification (AuthService, SessionManager, LoginView). Elias intègre la session dans ses modules.

#### Jour 1 - PrescriptionFormController + Session
**Objectif** : Utiliser le médecin connecté au lieu du RPPS hardcodé

**Tâches** :
- Modifier `PrescriptionFormController` pour récupérer le RPPS depuis `SessionManager`
- Supprimer le hardcoded `12345678901` et `setPreferredDoctorRpps()`
- Pré-remplir le médecin dans le formulaire avec l'utilisateur connecté
- Bloquer la création de prescription si l'utilisateur n'est pas un DOCTOR

**Checklist Jour 1 (S3)** :
- [ ] SessionManager injecté dans PrescriptionFormController
- [ ] RPPS récupéré dynamiquement depuis la session
- [ ] Guard : seul DOCTOR peut créer une prescription
- [ ] **COMMIT**

---

#### Jour 2 - ScanController + Session
**Objectif** : Utiliser le pharmacien connecté dans le scan et la validation

**Tâches** :
- Modifier `ScanController` pour récupérer le RPPS du pharmacien depuis `SessionManager`
- Modifier `PrescriptionValidator` et `AuditService` pour utiliser le vrai ID utilisateur
- Bloquer le scan/validation si l'utilisateur n'est pas un PHARMACIST
- Logger les scans avec l'ID réel du pharmacien connecté

**Checklist Jour 2 (S3)** :
- [ ] SessionManager injecté dans ScanController
- [ ] Pharmacien ID récupéré dynamiquement
- [ ] Guard : seul PHARMACIST peut scanner/valider
- [ ] Audit logs utilisent le vrai user ID
- [ ] **COMMIT**

---

#### Jour 3-5 - Guards + Tests Intégration
**Objectif** : Vérifier que chaque rôle a accès uniquement à ses fonctionnalités

**Tâches** :
- Ajouter des guards dans `PrescriptionDetailsController` (lecture seule pour PATIENT)
- Vérifier que `DoctorVerificationService` fonctionne avec les données de test réelles
- Tester le scénario complet **avec login** :
  1. Se connecter comme DOCTOR
  2. Créer une prescription
  3. Se déconnecter / Se connecter comme PHARMACIST
  4. Scanner et valider la prescription
  5. Vérifier les logs d'audit avec les bons IDs

**Checklist Jours 3-5 (S3)** :
- [ ] Guards selon les rôles
- [ ] Tests manuels scénario complet avec login
- [ ] Corrections de bugs liés au login
- [ ] **COMMIT**
- [ ] **MERGE vers main**

---

## 📦 Interface pour Adem (CE QUE TU DOIS EXPOSER)

Adem aura besoin de ces méthodes :

**Dans PrescriptionService** :
- `getPatientHistory()` - Pour afficher l'historique dans la fiche patient
- `getPrescriptionByNumber()` - Pour récupérer une prescription après scan QR

**Dans PrescriptionValidator** :
- `validateForDispensation()` - Pour valider une prescription scannée

---

## 📋 Résumé des Livrables

| Semaine | Livrable | Description |
|---------|----------|-------------|
| S1 J1 | PrescriptionRepository | Accès BDD prescriptions |
| S1 J2 | PrescriptionItemRepository | Gestion lignes médicaments |
| S1 J3 | PrescriptionService | Logique métier |
| S1 J4-5 | UI Formulaire | Création prescriptions |
| S2 J1 | UI Détails | Consultation prescriptions |
| S2 J2 | DoctorVerificationService | Vérification médecin (anti-fraude) |
| S2 J3 | PrescriptionValidator | Validation + UI alertes |
| S2 J4 | Dispensation | Livraison médicaments |
| S2 J5 | Tests + Merge | Scénarios complets |
| S3 J1 | PrescriptionForm + Session | Intégration login dans création prescription |
| S3 J2 | ScanController + Session | Intégration login dans scan/validation |
| S3 J3-5 | Guards + Tests | Vérification accès par rôle + scénarios complets |

---

## ✅ Checklist Finale (Avant Merge)

### Code
- [x] Tout compile sans erreur
- [ ] Pas de dépendances circulaires
- [ ] Commentaires sur méthodes publiques
- [ ] Gestion des exceptions

### Tests
- [ ] Créer prescription → OK
- [ ] Historique patient → OK
- [ ] Vérification médecin valide → OK
- [ ] Vérification médecin suspect → Alerte affichée
- [ ] Dispensation → OK

### Interface avec Adem
- [ ] getPatientHistory testé
- [ ] getPrescriptionByNumber testé
- [ ] Documentation écrite
- [ ] Pas de conflits avec main

---

## 📞 Communication avec Adem

| Quand | Action |
|-------|--------|
| Fin Jour 1 (S1) | Demander à Adem : statut patientExists() |
| Fin Semaine 1 | Proposer à Adem : tester intégration |
| Fin Jour 3 (S2) | Demander à Adem : tester scan QR avec validation |
| Fin Semaine 2 | Proposer : tester ensemble avant merge |

---

**Bonne chance ! 🚀**
