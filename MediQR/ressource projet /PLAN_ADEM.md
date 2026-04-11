# 📋 Plan de Travail - Adem
## Branche : `adem`

---

## 🎯 Objectif
Développer la **gestion des patients** et le **système QR Code**, plus le **journal d'audit**.

---

## 📊 Ordre de Priorité (du plus important au moins important)

### PRIORITÉ 1 : CRITIQUE 🔴
Sans ça, Elias ne peut pas créer de prescriptions !

1. **PatientRepository** (accès BDD)
2. **PatientService** (logique métier)
3. **PatientController + UI** (CRUD basique)

### PRIORITÉ 2 : IMPORTANT 🟡
Fonctionnalités essentielles pour l'application

4. **Formulaire Patient** (UI complète)
5. **Consultation Patient** (UI fiche détaillée)
6. **QRCodeService** (génération)

### PRIORITÉ 3 : MOYEN 🟢
Améliorations et features additionnelles

7. **ScanController** (lecture QR)
8. **AuditService** (journal d'audit)
9. **Polissage UI** (validation, messages d'erreur)

---

## 🗓️ Planning Détaillé

### ═══════════════════════════════════════════════════
### 📅 SEMAINE 1 : Fondations
### ═══════════════════════════════════════════════════

#### Jour 1 - PatientRepository
**Objectif** : Accès BDD pour les patients

**Tâches** :
- Créer le repository pour accéder aux données patients
- Implémenter la méthode pour trouver un patient par son numéro de sécurité sociale (SSN)
- Implémenter la méthode pour vérifier si un patient existe
- Tester avec des données bidons

**Méthodes clés pour Elias** :
- `findBySSN()` - Retourne un patient à partir de son SSN
- `exists()` - Vérifie si un patient existe

**⚠️ Important** : Ces deux méthodes sont utilisées par Elias. Fais-les bien et communique-lui quand c'est prêt !

**Checklist Jour 1** :
- [ ] Créer PatientRepository
- [ ] Implémenter findBySSN()
- [ ] Implémenter exists()
- [ ] Tester avec un patient bidon
- [ ] **COMMIT**

---

#### Jour 2 - PatientService
**Objectif** : Logique métier entre Repository et Controller

**Tâches** :
- Créer le service qui gère la logique métier des patients
- Connecter le service au repository
- Implémenter les méthodes que Elias utilisera
- Ajouter la validation des données (format SSN, email, téléphone)

**Méthodes pour interface Elias** :
- `getPatientBySSN()` - Retourne un patient (utilisé par Elias)
- `patientExists()` - Vérifie existence (utilisé par Elias)

**Méthodes pour ton CRUD** :
- `createPatient()` - Création avec validation
- `updatePatient()` - Modification avec validation
- `deletePatient()` - Suppression
- `getAllPatients()` - Liste tous les patients
- `searchPatients()` - Recherche

**Checklist Jour 2** :
- [ ] Créer PatientService
- [ ] Connecter PatientRepository
- [ ] Implémenter getPatientBySSN() et patientExists()
- [ ] Implémenter validation (SSN, email, téléphone)
- [ ] Tester tous les cas
- [ ] **COMMIT**

---

#### Jour 3-4 - PatientController + UI Liste
**Objectif** : Interface utilisateur pour voir/lister les patients

**Tâches** :
- Créer le controller qui gère les interactions UI
- Créer la vue liste des patients (TableView)
- Connecter la TableView au service
- Ajouter les boutons : Nouveau, Modifier, Supprimer
- Ajouter une barre de recherche

**Fichiers UI à créer** :
- Vue liste des patients (TableView avec colonnes)

**Checklist Jours 3-4** :
- [ ] Créer la vue liste patients
- [ ] Créer PatientController
- [ ] Connecter TableView au PatientService
- [ ] Ajouter boutons : Nouveau, Modifier, Supprimer
- [ ] Ajouter barre de recherche
- [ ] Tester : créer 3-4 patients bidons
- [ ] **COMMIT**

---

#### Jour 5 - Formulaire Patient (UI)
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
- [ ] Créer la vue formulaire patient
- [ ] Créer PatientFormController
- [ ] Connecter champs à l'objet Patient
- [ ] Validation en temps réel (bordures rouges si invalide)
- [ ] Gérer mode Création vs Édition
- [ ] **COMMIT**

---

### ═══════════════════════════════════════════════════
### 📅 SEMAINE 2 : QR Code et Audit
### ═══════════════════════════════════════════════════

#### Jour 1 - QRCodeService
**Objectif** : Générer des QR codes pour les prescriptions

**Tâches** :
- Analyser le QRCodeGenerator existant
- Créer le service de génération de QR
- Définir le format des données encodées dans le QR
- Générer le QR code à partir d'une prescription

**Format des données dans le QR** :
- Numéro de prescription
- RPPS du médecin
- SSN du patient

**Checklist Jour 1 (S2)** :
- [ ] Analyser QRCodeGenerator existant
- [ ] Créer QRCodeService
- [ ] Implémenter la génération
- [ ] Test : générer un QR code et l'afficher
- [ ] **COMMIT**

---

#### Jour 2 - ScanController
**Objectif** : Scanner et lire un QR code

**Tâches** :
- Créer le controller pour le scan
- Intégrer la webcam pour scanner en direct
- Implémenter le scan depuis un fichier image
- Décoder les données du QR

**Fichiers UI à créer** :
- Vue de scan (aperçu webcam + bouton scanner)

**Checklist Jour 2 (S2)** :
- [ ] Créer ScanController
- [ ] Intégrer bibliothèque webcam
- [ ] Implémenter scan depuis fichier
- [ ] Interface : bouton Scanner + zone d'aperçu
- [ ] **COMMIT**

---

#### Jour 3 - AuditService
**Objectif** : Tracer toutes les actions (sécurité/légal)

**Tâches** :
- Créer la table d'audit dans la BDD
- Créer le repository pour l'audit
- Créer le service de logging
- Logger les actions importantes

**Événements à tracer** :
- Création d'un patient
- Modification d'un patient
- Suppression d'un patient
- Consultation d'une prescription
- Connexion/Déconnexion
- Scan d'un QR code

**Checklist Jour 3 (S2)** :
- [ ] Créer table audit_log dans BDD
- [ ] Créer AuditRepository
- [ ] Créer AuditService
- [ ] Intégrer dans PatientService (log création/modif/suppression)
- [ ] **COMMIT**

---

#### Jour 4-5 - Intégration et Polissage
**Objectif** : Tout faire fonctionner ensemble

**Tâches** :
- Connecter QRCodeService au PrescriptionController (Elias)
- Ajouter bouton Voir QR dans détails prescription
- Tester scénario complet
- Corriger bugs
- Améliorer messages d'erreur

**Scénario de test** :
1. Créer patient
2. Créer prescription (avec Elias)
3. Générer QR
4. Scanner QR
5. Vérifier que tout fonctionne

**Checklist Jours 4-5 (S2)** :
- [ ] Connecter QRCodeService à PrescriptionController
- [ ] Ajouter bouton Voir QR
- [ ] Tester scénario complet
- [ ] Corriger bugs
- [ ] Améliorer messages d'erreur
- [ ] **COMMIT**
- [ ] **MERGE vers main** (après accord avec Elias)

---

## 📦 Interface pour Elias (CE QUE TU DOIS EXPOSER)

Elias aura besoin de ces méthodes. Assure-toi qu'elles fonctionnent bien :

**Dans PatientService** :
- `getPatientBySSN()` - Retourne un patient ou null
- `patientExists()` - Retourne vrai/faux

**Dans QRCodeService** :
- `decodeQRCode()` - Pour que Elias lise le QR

**Dans AuditService** :
- `logPrescriptionViewed()` - Elias appellera ça quand on consulte une prescription

---

## ✅ Checklist Finale (Avant Merge)

### Code
- [ ] Tout compile sans erreur
- [ ] Pas de System.out.println() (utiliser un logger)
- [ ] Commentaires sur méthodes publiques
- [ ] Gestion des exceptions (pas de catch vide)

### Tests
- [ ] Créer un patient → OK
- [ ] Modifier un patient → OK
- [ ] Supprimer un patient → OK
- [ ] Rechercher un patient → OK
- [ ] Générer QR code → OK
- [ ] Scanner QR code → OK

### Interface avec Elias
- [ ] Méthodes getPatientBySSN et patientExists testées
- [ ] Documentation écrite pour Elias
- [ ] Pas de conflits avec la branche main

---

## 🚨 Points d'Attention

### 1. SSN (Numéro Sécurité Sociale)
Format français : 15 chiffres
- Valider le format
- Supprimer espaces avant stockage

### 2. Concurrence
Si Elias crée une prescription pendant que tu modifies un patient → pas de conflit (tables différentes)

### 3. Dépendance Elias
Elias a besoin de `patientExists()` pour vérifier qu'un patient existe avant de créer une prescription. **Priorise cette méthode !**

---

## 📞 Communication avec Elias

| Quand | Action |
|-------|--------|
| Fin Jour 1 | Prévenir Elias : PatientRepository prêt |
| Fin Jour 2 | Prévenir Elias : patientExists() disponible |
| Fin Semaine 1 | Demander à Elias : tester avec prescriptions |
| Fin Semaine 2 | Proposer : tester ensemble avant merge |

---

**Bonne chance ! 🚀**
