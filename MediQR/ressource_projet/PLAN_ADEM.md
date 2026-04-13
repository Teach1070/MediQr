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
3. **PatientController + UI** (CRUD basique) ⏳ **À FAIRE**

### PRIORITÉ 2 : IMPORTANT 🟡
Fonctionnalités essentielles pour l'application

4. **Formulaire Patient** (UI complète) ⏳ **À FAIRE**
5. **Consultation Patient** (UI fiche détaillée) ⏳ **À FAIRE**
6. **QRCodeService** (génération) ⏳ **À FAIRE**

### PRIORITÉ 3 : MOYEN 🟢
Améliorations et features additionnelles

7. **ScanController** (lecture QR) ⏳ **À FAIRE**
8. **AuditService** (journal d'audit) ⏳ **À FAIRE**
9. **Polissage UI** (validation, messages d'erreur) ⏳ **À FAIRE**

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

#### Jour 3-4 - PatientController + UI Liste ⏳ À FAIRE
**Objectif** : Interface utilisateur pour voir/lister les patients

**Tâches** :
- ⏳ Créer le controller qui gère les interactions UI
- ⏳ Créer la vue liste des patients (TableView)
- ⏳ Connecter la TableView au service
- ⏳ Ajouter les boutons : Nouveau, Modifier, Supprimer
- ⏳ Ajouter une barre de recherche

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

#### Jour 5 - Formulaire Patient (UI) ⏳ À FAIRE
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

#### Jour 1 - QRCodeService ⏳ À FAIRE
**Objectif** : Générer des QR codes pour les prescriptions

**Tâches** :
- ⏳ Analyser le QRCodeGenerator existant
- ⏳ Créer le service de génération de QR
- ⏳ Définir le format des données encodées dans le QR
- ⏳ Générer le QR code à partir d'une prescription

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

#### Jour 2 - ScanController ⏳ À FAIRE
**Objectif** : Scanner et lire un QR code

**Tâches** :
- ⏳ Créer le controller pour le scan
- ⏳ Intégrer la webcam pour scanner en direct
- ⏳ Implémenter le scan depuis un fichier image
- ⏳ Décoder les données du QR

**Fichiers UI à créer** :
- Vue de scan (aperçu webcam + bouton scanner)

**Checklist Jour 2 (S2)** :
- [ ] Créer ScanController
- [ ] Intégrer bibliothèque webcam
- [ ] Implémenter scan depuis fichier
- [ ] Interface : bouton Scanner + zone d'aperçu
- [ ] **COMMIT**

---

#### Jour 3 - AuditService ⏳ À FAIRE
**Objectif** : Tracer toutes les actions (sécurité/légal)

**Tâches** :
- ⏳ Créer la table d'audit dans la BDD
- ⏳ Créer le repository pour l'audit
- ⏳ Créer le service de logging
- ⏳ Logger les actions importantes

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

#### Jour 4-5 - Intégration et Polissage ⏳ À FAIRE
**Objectif** : Tout faire fonctionner ensemble

**Tâches** :
- ⏳ Connecter QRCodeService au PrescriptionController (Elias)
- ⏳ Ajouter bouton Voir QR dans détails prescription
- ⏳ Tester scénario complet
- ⏳ Corriger bugs
- ⏳ Améliorer messages d'erreur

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
- ✅ `getPatientBySSN()` - Retourne un patient ou null
- ✅ `patientExists()` - Retourne vrai/faux

**Dans QRCodeService** :
- ⏳ `decodeQRCode()` - Pour que Elias lise le QR

**Dans AuditService** :
- ⏳ `logPrescriptionViewed()` - Elias appellera ça quand on consulte une prescription

---

## ✅ Checklist Finale (Avant Merge)

### Code
- [x] Tout compile sans erreur
- [ ] Pas de System.out.println() (utiliser un logger)
- [ ] Commentaires sur méthodes publiques
- [ ] Gestion des exceptions (pas de catch vide)

### Tests
- [x] Créer un patient → OK
- [x] Modifier un patient → OK
- [x] Supprimer un patient → OK
- [x] Rechercher un patient → OK
- [ ] Générer QR code → ⏳
- [ ] Scanner QR code → ⏳

### Interface avec Elias
- [x] Méthodes getPatientBySSN et patientExists testées
- [x] Documentation écrite pour Elias
- [ ] Pas de conflits avec la branche main

---

## 🚨 Points d'Attention

### 1. SSN (Numéro Sécurité Sociale)
Format français : 15 chiffres
- ✅ Valider le format (fait dans PatientService)
- ✅ Supprimer espaces avant stockage (fait dans PatientRepository)

### 2. Concurrence
Si Elias crée une prescription pendant que tu modifies un patient → pas de conflit (tables différentes)

### 3. Dépendance Elias
Elias a besoin de `patientExists()` pour vérifier qu'un patient existe avant de créer une prescription. **C'est déjà fait !** ✅

---

## 📞 Communication avec Elias

| Moment | Action | Statut |
|--------|--------|--------|
| Fin Jour 1 | Prévenir Elias : PatientRepository prêt | ✅ FAIT |
| Fin Jour 2 | Prévenir Elias : patientExists() disponible | ✅ FAIT |
| Fin Semaine 1 | Demander à Elias : tester avec prescriptions | ⏳ Prochaine étape |
| Fin Semaine 2 | Proposer : tester ensemble avant merge | ⏳ À venir |

---

**Bonne chance ! 🚀**

---

## 📝 Résumé visuel

```
SEMAINE 1                    SEMAINE 2
┌─────────┐ ┌─────────┐     ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐
│ Jour 1  │ │ Jour 2  │     │ Jour 1  │ │ Jour 2  │ │ Jour 3  │ │ Jour 4-5│
│Patient  │ │Patient  │     │QRCode   │ │Scan     │ │Audit    │ │Intégra- │
│Repo ✅  │ │Service ✅│     │Service ⏳│ │Controller⏳││Service ⏳│ │tion ⏳   │
└─────────┘ └─────────┘     └─────────┘ └─────────┘ └─────────┘ └─────────┘
     │            │
     └────────────┼──────────────────────────────────────────────
                  ↓
           ┌─────────────┐
           │ Jour 3-5    │
           │UI Patient ⏳ │
           │(Controller, │
           │ Formulaire) │
           └─────────────┘
```
