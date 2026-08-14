# MediQR

## Auteurs

- Groupe C112
- g65705 Elias
- g63860 Adem

## Description du Projet

Ce projet appelé MediQR est une application Java permettant de gérer des patients, des médecins, des médicaments et des prescriptions médicales.
Chaque prescription possède un QR code unique. Lors du scan avec la douchette D5100Y 2D USB Barcode Scanner, l’application retrouve directement la prescription, vérifie sa validité et affiche les médicaments prescrits.
L’objectif du projet est de faciliter la consultation et le suivi des prescriptions grâce à une gestion simple, claire et rapide.

## Diagramme de Classe

Le diagramme de classes ci-dessous illustre la structure du modèle de l’application.

![Diagramme de classes](diagramme-classes.onverra)

## Choix de l'Architecture

L'architecture retenue pour ce projet est (MVC) model-view-controller.

Le projet est organisé de la manière suivante :
- **model** : contient les classes métier comme Patient, Doctor, Medicine, Prescription, PrescriptionItem, Dispensation et DispensationItem ;
- **view** : contient les fichiers FXML de l’interface graphique ;
- **controller** : contient les contrôleurs JavaFX ;
- **repository** : gère l’accès aux données avec SQLite ;
- **service** : contient la logique métier ;
- **util** : contient les outils annexes comme la génération de QR code.

Ce choix permet de séparer clairement l’interface, la logique métier et la persistance des données.

## Fonctionnalités de validation pharmacien

> ⚠️ **Cette fonctionnalité n'était absolument pas prévue dans le cahier des charges initial.**
> Lors de la phase de test, nous nous sommes rendu compte qu'il manquait un mécanisme pour mémoriser les refus de dispensation. Nous avons donc ajouté ce système en cours de développement pour garantir la traçabilité des décisions pharmaceutiques.

### Système d'alertes
L'application intègre un système de validation des prescriptions côté pharmacien qui détecte automatiquement les anomalies suivantes :
- **PRESCRIPTION_EXPIRED** : prescription expirée
- **DOCTOR_INACTIVE** : médecin inactif ou suspendu
- **PRESCRIPTION_ALREADY_DISPENSED** : prescription déjà complètement dispensée
- **PRESCRIPTION_REFUSED** : prescription précédemment refusée par un pharmacien
- **PATIENT_UNKNOWN** : patient inexistant dans la base

### Refus de prescription avec persistance
Lorsqu'un pharmacien refuse une prescription (bouton "Refuser"), le refus est :
- **Persisté en base** dans la table `prescription_rejection` (pharmacien, date, motif)
- **Journalisé** dans l'audit log (`VALIDATION_REJECTED`)
- **Détecté lors des scans ultérieurs** via l'alerte `PRESCRIPTION_REFUSED`

Un bandeau rouge s'affiche immédiatement dans l'interface si la prescription scannée a déjà été refusée.

### QR codes de test avec alertes
Des QR codes de test ont été générés pour couvrir les différents cas d'alertes :
1. Prescription expirée (`test_qrcodes/1-ALERTE_EXPIREE.png`)
2. Médecin inactif (`test_qrcodes/2-MEDECIN_INACTIF.png`)
3. Prescription déjà dispensée (`test_qrcodes/3-DEJA_DISPENSEE.png`)
4. Alertes multiples (`test_qrcodes/4-ALERTES_MULTIPLES.png`)

Ces QR codes sont disponibles dans le dossier `test_qrcodes/` et pointent vers des prescriptions de test insérées dans la base.

## Plan de Test Fonctionnels

Les tests fonctionnels élémentaires pour le projet sont les suivants :

- Création, modification, suppression et recherche d'un patient
- Création d'une prescription avec médicaments
- Génération et scan d'un QR code de prescription
- Vérification de l'authenticité du médecin (RPPS)
- Validation d'une prescription avant dispensation (expiration, médecin actif, déjà dispensée)
- Refus de prescription avec persistance en base et détection au rescan

## Calendrier Hebdomadaire des Tâches

### Semaine 1 - 6H
| Qui   | Description                                 |
|-------|---------------------------------------------|
| Tous  | Analyse du projet et définition des besoins |
| Adem  | Réalisation du diagramme de classes         |
| Tous  | Choix de l’architecture MVC                 |
| Elias | Initialisation du dépôt Git                 |
| Elias | Mise en place du projet JavaFX / Maven      |

### Semaine 2 - 6H
| Qui   | Description                                   |
|-------|-----------------------------------------------|
| Elias | Création des packages Java                    |
| Tous  | Création du model Package                     |
| Tous  | Création et liaison des vues FXML principales |
| Adem  | Création du schema de la base de données      |

### Semaine 3 - 6H
| Qui   | Description                                                 |
|-------|-------------------------------------------------------------|
| Elias | Développement de la gestion des patients                    |
| Adem  | Développement de la gestion des médecins et des médicaments |
| Tous  | Développement de la gestion des prescriptions               |
| Tous  | Liaison entre modèle la base de données et interface        |
| Tous  | Création de la base de données SQLite                       |

### Semaine 4 - 6H
| Qui   | Description |
|-------|---|
| Elias | Intégration de la génération de QR codes |
| Adem  | Développement de l’écran de scan |
| Tous  | Développement de l’historique |
| Tous  | Création des vues FXML principales |

### Semaine 5 - 6H
| Qui | Description |
|---|---|
| Tous | Finalisation du projet |
| Tous | Correction des bugs |
| Tous | Tests fonctionnels finaux |
| Tous | Préparation de la démonstration orale et du README |

## Installation et Utilisation

### Prérequis

- Java 21
- Maven 3.8+
- SQLite 3.x

### Cloner le repository

```bash
git clone <url-du-depot>
cd MediQR
```

### Démarrer le projet

```bash
mvn clean javafx:run
```

Ou exécuter la classe `com.medimanager.MainApp`.

### Données de test

Après le premier lancement, la base de données est initialisée automatiquement avec des données de test :

- **Médecin** : p.moreau@medecin.fr / password123
- **Pharmacien** : p.roux@pharmacie.fr / password123
- **Patient** : Jean MARTIN (SSN : 187065432109876)

## Problèmes connus de l'application

Lors de la réalisation des tests fonctionnels, nous avons constaté les problèmes suivants :

- Le RPPS du médecin est encore hardcodé (`12345678901`) dans certains formulaires en l'absence de session utilisateur.
- La vue `PharmacistView.fxml` (validation manuelle par numéro) est présente mais non accessible depuis le flux principal : le pharmacien est redirigé directement vers `ScanView` après le login.

## Retrospective

Nous avons constaté les différences suivantes entre le diagramme de classes imaginé au départ et l'implémentation réalisée :

- **Journal d'audit (AuditService)** :  
  L'audit log n'était pas prévu dans l'analyse initiale. Il a été ajouté pour tracer les actions importantes du système (création/modification/suppression de patients, consultation de prescriptions, scan et génération de QR codes, validation de prescriptions). Cela permet une meilleure traçabilité et sécurité, bien que ce ne fasse pas partie du périmètre initial du projet.

- **Vue des prescriptions par patient** :  
  Affichage direct des prescriptions d'un patient depuis la liste des patients, avec visualisation du QR code. Cette fonctionnalité n'était pas prévue initialement.

- **Système de login et gestion de sessions** :  
  Le système d'authentification avec rôles (Doctor / Pharmacist / Patient / Admin) n'était **pas du tout prévu** dans l'analyse initiale. L'application devait démarrer directement sans login. Cette feature a été ajoutée en Semaine 3 pour améliorer la sécurité et la traçabilité, bien qu'elle ne fasse pas partie du cahier des charges original. Adem développe la partie authentification (AuthService, SessionManager, LoginView) et Elias intègre la session dans les modules Prescription et Scan.

- **Système de validation pharmacien avec persistance des refus** :
  **Cette fonctionnalité n'était absolument pas prévue dans le cahier des charges initial.** C'est en testant le workflow pharmacien que nous nous sommes rendu compte qu'un refus n'était pas mémorisé : un pharmacien pouvait refuser une prescription, mais en la rescanant une seconde fois, aucune trace du refus n'apparaissait. Nous avons donc ajouté entièrement cette fonctionnalité en cours de développement : table `prescription_rejection`, alerte `PRESCRIPTION_REFUSED`, bandeau visuel dans l'interface, et bouton "Refuser" directement accessible sans passer par la validation. Cela garantit une traçabilité complète des décisions pharmaceutiques.

- **QR codes de test avec alertes** :
  **Non prévu initialement.** Des QR codes de test ont été créés pour simuler différents cas d'alertes (prescription expirée, médecin inactif, déjà dispensée) afin de tester le workflow de validation/refus sans dépendre de données réelles.

- **Suppression de classes et vues stub non utilisées** :
  Lors du nettoyage final du code, nous avons identifié et supprimé les classes vides qui avaient été créées lors de l'initialisation de l'architecture en couches (MVC) mais n'ont jamais été utilisées :
  - `PharmacistService` : le `PharmacistController` utilise directement `PrescriptionService` et `PrescriptionValidator` sans passer par un service intermédiaire dédié au pharmacien ;
  - `DashboardService` : le dashboard n'a pas été implémenté fonctionnellement, donc aucun service associé n'était nécessaire ;
  - `PharmacistRepository` : les données des pharmaciens sont gérées via `AuthRepository` et le modèle `User` avec rôles, aucun repository dédié n'était requis.
  Nous avons aussi supprimé le modèle vide `Pharmacist`, les contrôleurs et vues FXML vides restants : `DashboardController`, `DispensationController`, `DoctorController`, `MedicineController`, ainsi que `DashboardView.fxml`, `DispensationHistoryView.fxml`, `DoctorView.fxml` et `MedicineView.fxml`.
  Ces éléments étaient des résidus de la phase de conception initiale.

- **Nettoyage des utilitaires** :
  La classe vide `Validator` a été supprimée, car la validation métier est directement prise en charge par les services (`PatientService`, `DoctorVerificationService`, `PrescriptionValidator`). `PasswordHasher` reste conservée et utilisée par `AuthService` pour hacher les mots de passe avec PBKDF2.
