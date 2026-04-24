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

## Plan de Test Fonctionnels

Les tests fonctionnels élémentaires pour le projet sont les suivants :

- Création, modification, suppression et recherche d'un patient
- Création d'une prescription avec médicaments
- Génération et scan d'un QR code de prescription
- Vérification de l'authenticité du médecin (RPPS)
- Validation d'une prescription avant dispensation (expiration, médecin actif, déjà dispensée)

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

- La gestion des rôles et du login n'est pas fonctionnelle (l'application démarre directement sur la liste des patients sans authentification).
- Le RPPS du médecin est hardcodé (`12345678901`) dans certains formulaires en l'absence de session utilisateur.
- Certaines vues (Doctor, Pharmacist, Medicine, Dashboard) sont des coquilles vides non fonctionnelles.

## Retrospective

Nous avons constaté les différences suivantes entre le diagramme de classes imaginé au départ et l'implémentation réalisée :

- **Journal d'audit (AuditService)** :  
  L'audit log n'était pas prévu dans l'analyse initiale. Il a été ajouté pour tracer les actions importantes du système (création/modification/suppression de patients, consultation de prescriptions, scan et génération de QR codes, validation de prescriptions). Cela permet une meilleure traçabilité et sécurité, bien que ce ne fasse pas partie du périmètre initial du projet.

- **Vue des prescriptions par patient** :  
  Affichage direct des prescriptions d'un patient depuis la liste des patients, avec visualisation du QR code. Cette fonctionnalité n'était pas prévue initialement.

- **Système de login et gestion de sessions** :  
  Le système d'authentification avec rôles (Doctor / Pharmacist / Patient / Admin) n'était **pas du tout prévu** dans l'analyse initiale. L'application devait démarrer directement sans login. Cette feature a été ajoutée en Semaine 3 pour améliorer la sécurité et la traçabilité, bien qu'elle ne fasse pas partie du cahier des charges original. Adem développe la partie authentification (AuthService, SessionManager, LoginView) et Elias intègre la session dans les modules Prescription et Scan.

- **Classes utilitaires vides** :  
  Les classes `Validator` et `PasswordHasher` dans le package `util` sont présentes dans l'architecture mais n'ont pas été implémentées initialement car la validation a été placée directement dans les services (`PatientService`, `DoctorVerificationService`). `PasswordHasher` sera implémenté dans le cadre du système de login (Semaine 3).
