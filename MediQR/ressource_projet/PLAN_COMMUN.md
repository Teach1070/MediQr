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
| **Écran de login** | ❌ Absent | Pas d'authentification au démarrage |
| **Gestion de rôles** | ❌ Absente | Pas de distinction Doctor / Pharmacist / Patient |
| **Sécurité par session** | ❌ Absente | Aucune vérification d'identité |

> L'application démarre directement sur le Dashboard sans aucune authentification. Toutes les vues sont accessibles librement depuis la sidebar.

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
| 7 | **Système de login** | **Haute** | ⏳ **Semaine 3** |

**Interface pour Elias :**
- getPatientBySSN() : Retourne un patient ✅
- patientExists() : Vérifie existence ✅
- SessionManager.getCurrentUser() : Retourne l'utilisateur connecté ⏳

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
| **Reste à faire** | AuditService ✅<br>Polissage qualité (logger, commentaires, exceptions)<br>**Login / gestion de rôles** ⏳ **S3 - Adem**<br>Compléter les vues vides (Doctor, Pharmacist, Medicine, Dashboard) | Prescription ✅<br>Validation ✅<br>Anti-fraude ✅<br>**Intégration login dans modules Elias** ⏳ **S3 - Elias** | Dépend des avancées d'Elias |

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
