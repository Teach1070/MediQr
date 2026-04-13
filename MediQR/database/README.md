# 🗄️ Base de données MediQR - SQLite

Ce dossier contient les scripts SQL pour créer la base de données SQLite de l'application MediQR.

---

## ✅ Pourquoi SQLite ?

| Avantage | Description |
|----------|-------------|
| **Simple** | Pas de serveur à installer/configurer |
| **Portable** | Un seul fichier `.db` |
| **Léger** | Parfait pour un projet étudiant |
| **Zero-config** | Ça marche immédiatement |
| **Versioning** | Facile à partager avec l'équipe |

---

## 📁 Fichiers

| Fichier | Description |
|---------|-------------|
| `README.md` | Ce fichier |

> **Note :** Les scripts SQL (`mediqrdatabase.sql` et `02_data_test.sql`) sont situés dans `src/main/resources/` pour être embarqués dans le JAR par Maven.

---

## 🚀 Installation (Automatique !)

**Rien à faire manuellement !** L'application crée automatiquement la base de données au premier lancement.

### Ce qui se passe automatiquement :
1. Le dossier `data/` est créé dans le projet
2. Le fichier `data/mediqr.db` est créé
3. Les tables sont initialisées

### Emplacement de la base de données :
```
MediQR/
├── data/
│   └── mediqr.db          ← Votre base de données SQLite
├── src/
├── pom.xml
└── ...
```

---

## 🔧 Installation manuelle (optionnel)

Si vous voulez créer la base manuellement :

### Avec SQLite CLI :
```bash
# Créer le dossier data
mkdir data

# Créer la base de données (les scripts sont dans src/main/resources/)
sqlite3 data/mediqr.db < src/main/resources/mediqrdatabase.sql
sqlite3 data/mediqr.db < src/main/resources/02_data_test.sql

# Vérifier
sqlite3 data/mediqr.db ".tables"
```

### Avec un outil graphique :
1. Installer **DB Browser for SQLite** (https://sqlitebrowser.org/)
2. Créer une nouvelle base de données `data/mediqr.db`
3. Ouvrir et exécuter `src/main/resources/mediqrdatabase.sql`
4. Ouvrir et exécuter `src/main/resources/02_data_test.sql`

---

## 📊 Schéma de la base de données

### Tables principales

```
patient (PK: social_security_number)
    ↓ 1:*
prescription (PK: id, FK: patient_ssn, doctor_rpps)
    ↓ 1:*
prescription_item (PK: id, FK: prescription_id, medicine_id)
    ↓ 1:*
dispensation (PK: id, FK: prescription_id, pharmacist_rpps)
    ↓ 1:*
dispensation_item (PK: id, FK: dispensation_id, prescription_item_id)
```

### Tables annexes
- `doctor` : Médecins prescripteurs
- `pharmacist` : Pharmaciens dispensateurs
- `medicine` : Catalogue de médicaments
- `audit_log` : Journal d'audit des actions

---

## 👤 Données de test

**L'application inclut des données de test automatiques** au premier démarrage !

### Patients (8)
- Jean MARTIN (SSN: 187065432109876)
- Marie DUBOIS (SSN: 287065432109877)
- Pierre BERNARD (SSN: 387065432109878)
- etc.

### Médecins (5)
- Dr. Philippe MOREAU (RPPS: 12345678901)
- Dr. Nathalie SIMON (RPPS: 12345678902)
- etc.

### Mot de passe pour tous : `password123`

---

## 🛠️ Outils recommandés pour voir les données

| Outil | Plateforme | Lien |
|-------|------------|------|
| **DB Browser for SQLite** | Win/Mac/Linux | https://sqlitebrowser.org/ |
| **SQLiteStudio** | Win/Mac/Linux | https://sqlitestudio.pl/ |
| **DBeaver** | Win/Mac/Linux | https://dbeaver.io/ |
| **Extension VS Code** | VS Code | Search "SQLite" in extensions |

---

## 📋 Commandes SQL utiles (à exécuter dans un outil SQLite)

### Voir toutes les tables :
```sql
.tables
```

### Schéma d'une table :
```sql
.schema patient
```

### Voir tous les patients :
```sql
SELECT * FROM patient;
```

### Voir les prescriptions d'un patient :
```sql
SELECT * FROM prescription 
WHERE patient_ssn = '187065432109876';
```

### Voir le journal d'audit :
```sql
SELECT * FROM audit_log 
ORDER BY timestamp DESC 
LIMIT 10;
```

---

## ⚠️ Différences avec MySQL

| MySQL | SQLite |
|-------|--------|
| `AUTO_INCREMENT` | `AUTOINCREMENT` |
| `BOOLEAN` | `INTEGER` (0 ou 1) |
| `VARCHAR(n)` | `TEXT` |
| `TIMESTAMP` | `TEXT` ou `DATETIME` |
| `REGEXP` | `GLOB` |
| Clés étrangères activées par défaut | `PRAGMA foreign_keys = ON` nécessaire |

---

## 🔄 Réinitialisation

Pour tout effacer et recommencer :

```bash
# Supprimer simplement le fichier
delete data/mediqr.db     # Windows
rm data/mediqr.db         # Linux/Mac
```

Au prochain démarrage de l'application, la base sera recréée avec les données de test.

---

## 📝 Notes

- La base de données est un **fichier local** : `data/mediqr.db`
- **Ne pas commit** ce fichier dans Git (ajouter à `.gitignore`)
- Chaque membre de l'équipe a sa propre base locale
- Parfait pour le développement et les démos
