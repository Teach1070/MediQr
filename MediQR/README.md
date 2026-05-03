# MediQR

## Auteurs

- Groupe C112
- g65705 Elias
- g63860 Adem

## Description du projet

MediQR est une application JavaFX de gestion de prescriptions medicales.
L'application permet :

- la gestion des patients
- la creation de prescriptions par un medecin connecte
- la generation de QR codes pour les prescriptions
- le scan d'une prescription via douchette USB ou fichier image
- la validation de la prescription par un pharmacien
- l'affichage d'alertes en cas de risque ou d'anomalie
- la dispensation partielle ou totale des medicaments
- la consultation des ordonnances par le patient en lecture seule
- la journalisation des actions dans un audit log

Le projet utilise la librairie ZXing pour la generation et la lecture de QR codes.

## Besoins couverts

Le projet repond au besoin principal suivant : faciliter la creation, la verification et la dispensation de prescriptions medicales tout en ameliorant la tracabilite des actions.

Les roles principaux sont :

- `DOCTOR` : cree les prescriptions
- `PHARMACIST` : scanne, valide et dispense
- `PATIENT` : consulte ses ordonnances en lecture seule via son numero de securite sociale

## Architecture

L'architecture retenue est `MVC`.

Organisation principale du projet :

- `model` : entites metier (`Patient`, `Doctor`, `Prescription`, `PrescriptionItem`, `Dispensation`, etc.)
- `controller` : controleurs JavaFX
- `repository` : acces a la base SQLite via pattern Repository
- `service` : logique metier
- `util` : outils annexes (hash, QR code, validations)
- `src/main/resources` : vues FXML et scripts SQL

Ce choix permet de separer l'interface, la logique metier et la persistance.

## Vues principales

Les vues principales de l'application sont :

- `LoginView.fxml`
- `PatientView.fxml`
- `PatientFormView.fxml`
- `PatientLookupView.fxml`
- `PatientPrescriptionsView.fxml`
- `PrescriptionFormView.fxml`
- `PrescriptionDetailsView.fxml`
- `ScanView.fxml`
- `DispensationHistoryView.fxml`
- `AuditLogView.fxml`

## Base de donnees

L'application utilise SQLite.

La base est creee automatiquement au premier lancement :

- fichier local : `data/mediqr.db`
- schema : `src/main/resources/mediqrdatabase.sql`
- donnees de test : `src/main/resources/02_data_test.sql`

Tables principales :

- `patient`
- `doctor`
- `pharmacist`
- `medicine`
- `prescription`
- `prescription_item`
- `dispensation`
- `dispensation_item`
- `audit_log`

## Comptes et donnees de test

### Comptes medecins

Tous les comptes de test utilisent le mot de passe :

```text
password123
```

Exemples :

- `p.moreau@medecin.fr`
- `n.simon@medecin.fr`
- `a.laurent@medecin.fr`
- `c.michel@medecin.fr`

Le compte `n.garcia@medecin.fr` existe mais est inactif.

### Comptes pharmaciens

Exemples :

- `p.roux@pharmacie.fr`
- `i.fournier@pharmacie.fr`
- `m.girard@pharmacie.fr`

Mot de passe :

```text
password123
```

### Acces patient

Le patient ne se connecte pas avec email/mot de passe.
Il passe par l'acces patient et saisit son numero de securite sociale.

Exemples :

- `187065432109876` : Jean MARTIN
- `287065432109877` : Marie DUBOIS
- `387065432109878` : Pierre BERNARD

## Lancement du projet

### Prerequis

- Java 21
- Maven
- JavaFX 21

### Compilation

```powershell
mvn -DskipTests compile
```

### Lancement via Maven

```powershell
mvn javafx:run
```

### Lancement via IntelliJ

Utiliser la classe principale :

```text
com.medimanager.Main
```

Ne pas lancer directement `com.medimanager.MainApp` avec un classpath simple.

## Fonctionnement apres clone

Apres un simple clone :

1. lancer l'application
2. la base SQLite est creee automatiquement si elle n'existe pas
3. les donnees de test sont chargees automatiquement

Si la base locale a ete creee avant la correction des mots de passe hashes, il peut etre necessaire de supprimer une seule fois :

```text
data/mediqr.db
```

puis de relancer l'application.

## Scenario fonctionnel principal

1. Se connecter comme medecin
2. Selectionner un patient
3. Creer une prescription
4. Generer le QR code
5. Se deconnecter
6. Se connecter comme pharmacien
7. Scanner la prescription
8. Valider la prescription
9. Accepter ou refuser en cas d'alertes
10. Dispenser totalement ou partiellement les medicaments
11. Verifier les entrees dans l'audit log

## Plan de tests fonctionnels elementaires

- Login medecin valide
- Login pharmacien valide
- Refus de login pour compte inactif
- Acces patient via SSN
- Creation d'un patient
- Modification d'un patient
- Creation d'une prescription avec au moins un medicament
- Verification du RPPS medecin
- Generation d'un QR code
- Scan d'un QR code valide
- Detection d'une prescription expiree
- Detection d'une prescription deja dispensee
- Affichage des alertes pharmacien
- Acceptation malgre alertes avec justification
- Refus d'une prescription avec journalisation
- Dispensation partielle
- Dispensation totale
- Verification de l'audit log

## Repartition generale des taches

### Adem

- gestion des patients
- QR code generation et scan
- audit log
- login, session et roles
- acces patient en lecture seule

### Elias

- gestion des prescriptions
- details prescription
- verification d'authenticite du medecin
- validation des prescriptions
- alertes pharmacien
- dispensation
- integration finale avec login

## Differences entre analyse initiale et implementation finale

- un systeme complet de login et de session a ete ajoute en cours de projet
- la validation pharmacien et l'audit ont pris plus de place que prevu initialement
- la dispensation a ete integree directement au flux de scan/validation
- l'acces patient a ete implemente en lecture seule via SSN sans mot de passe

## Bugs connus et limites

- dans certains environnements Windows/JDK, `mvn test` peut echouer a cause d'un verrouillage de jars dans `.m2`
- si une ancienne base locale est conservee, le login peut afficher un message lie au format de hash ; supprimer `data/mediqr.db` puis relancer corrige le probleme
- certains textes de l'interface contiennent encore des problemes d'encodage sur les accents
- `module-info.java` n'est pas encore integre dans le build principal, car l'environnement Maven/JDK local echoue en compilation modulaire sur les jars dependances
- la couverture de tests superieure a 80% n'est pas demontree par un rapport de couverture dans l'etat actuel du projet

## Tests automatiques

Des tests unitaires existent pour une partie du projet, notamment :

- services d'authentification
- verification medecin
- validation de prescription
- dispensation
- audit
- repositories principaux

La compilation du code principal passe avec :

```powershell
mvn -DskipTests compile
```

## Fichiers utiles

- `pom.xml`
- `src/main/resources/mediqrdatabase.sql`
- `src/main/resources/02_data_test.sql`
- `database/README.md`
- `ressource_projet/PLAN_ELIAS.md`
- `ressource_projet/PLAN_ADEM.md`
- `ressource_projet/enonce-projet-2025-2026.pdf`

## Remarques finales

Le flux principal du projet est fonctionnel :

- patient
- prescription
- QR code
- scan
- validation
- alertes
- dispensation
- audit

Le projet reste toutefois perfectible sur la partie qualite finale de rendu, couverture de tests et robustesse de l'environnement Windows local.
