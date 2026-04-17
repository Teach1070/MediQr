# 📋 Plan de Répartition du Travail - MediQR

> **Documents associés :**
> - Plan Adem detaille : PLAN_ADEM.md
> - Plan Elias detaille : PLAN_ELIAS.md  
> - Use cases supplementaires : USE_CASES_SUPPLEMENTAIRES.md

---

## Equipe
- **Adem** -> Branche `adem` -> Voir PLAN_ADEM.md
- **Elias** -> Branche `elias` -> Voir PLAN_ELIAS.md
- **Main** -> Integration stable

---

## Par Ou Commencer ?

### Adem (Semaine 1)
1. Jour 1 : PatientRepository
2. Jour 2 : PatientService  
3. Jour 3-5 : PatientController + UI

**⚠️ Elias attend patientExists() pour creer des prescriptions !**

### Elias (Semaine 1)
1. Jour 1 : PrescriptionRepository
2. Jour 2 : PrescriptionItemRepository
3. Jour 3 : PrescriptionService
4. Jour 4-5 : Formulaire Prescription UI

**⚠️ Attends que Adem pousse patientExists() !**

---

## Repartition des Use Cases

### Adem - Module Patient + QR Code + Audit

| # | Use Case | Priorite |
|---|----------|----------|
| 1 | Creer un dossier patient | Haute |
| 2 | Ajouter/Supprimer un patient | Haute |
| 3 | Consulter un dossier patient | Haute |
| 4 | Generer un code QR | Moyenne |
| 5 | Scanner le QR code | Moyenne |
| 6 | Journal d'audit | Moyenne |

**Interface pour Elias :**
- getPatientBySSN() : Retourne un patient
- patientExists() : Verifie existence

### Elias - Module Prescription + Validation

| # | Use Case | Priorite |
|---|----------|----------|
| 1 | Faire des prescriptions | Haute |
| 2 | Consulter la prescription | Haute |
| 3 | Voir historique prescription | Moyenne |
| 4 | Verifier/Valider prescription | Haute |
| 5 | Dispensation medicaments | Basse |
| 6 | Verification authenticite medecin | Haute |

**Interface pour Adem :**
- getPatientHistory() : Historique prescriptions
- getPrescriptionByNumber() : Recherche par numero

---

## Planning 2 Semaines

| Semaine | Adem | Elias | Sync |
|---------|------|-------|------|
| S1 | Patient CRUD + UI | Prescription CRUD + UI | Fin S1 : Test integration |
| S2 | QR Code + Audit | Validation + Anti-fraude | Fin S2 : Merge vers main |

---

## Regles pour Eviter les Conflits

### 1. Fichiers a ne PAS modifier sans prevenir
- DatabaseConnection.java - Configuration DB commune
- Main.java - Point d'entree
- pom.xml - Dependances Maven

### 2. Communication obligatoire si :
- Modification d'un model existant
- Ajout de methode publique dans un service
- Changement de structure de table DB
- Modification du pom.xml

---

## Workflow Git

### Quotidien
```
1. Recuperer dernieres modifs de main
2. Travailler sur sa branche
3. Commit avec message clair
4. Push sur sa branche
```

### Merge vers main (quand feature prete)
- Via GitLab : Create Merge Request
- Ou manuellement apres accord

---

## Points d'Integration

### Modeles partages
- Patient.java - Adem ecrit, Elias lit
- Prescription.java - Elias ecrit
- PrescriptionItem.java - Elias ecrit
- Medicine.java - Lecture seule

### Dependance cle
```
Adem (Jour 2) --patientExists()--> Elias (Jour 3+)
```

---

## Checklist avant Merge

- [ ] Code compile sans erreur
- [ ] Tests unitaires passent
- [ ] Pas de conflits avec main
- [ ] Feature testee manuellement
- [ ] L'autre personne est prevenue

---

**Version : 1.0 - Date : 09/04/2025**
