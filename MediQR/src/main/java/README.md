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

### Cloner le repository
git clone

### Démarrez le projet en exécutant la commande

## Problèmes connus de l'application
;
Lors de la réalisation des tests fonctionnels, nous avons constaté les problèmes suivants :
- 

## Retrospective
;
Nous avons constaté les différences suivantes entre le diagramme de classes imaginées au départ et l'implémentation réalisée :
- 


