# Plateforme de Signalement Urbain - FactuSmart

Application JavaFX pour la gestion et le suivi des problèmes urbains avec base de données MySQL.

## Prérequis

- Java JDK 11 ou supérieur
- Maven 3.6+
- XAMPP (avec MySQL/MariaDB activé)
- JavaFX SDK (inclus via Maven)

## Installation

### 1. Configuration de la base de données

**Option A : Via phpMyAdmin (Recommandé)**

1. Démarrez XAMPP et activez le service MySQL
2. Ouvrez phpMyAdmin (http://localhost/phpmyadmin)
3. Cliquez sur l'onglet "SQL" en haut
4. Copiez-collez le contenu du fichier `database/java_db.sql` dans la zone de texte
5. Cliquez sur "Exécuter"

**Option B : Via l'import de fichier dans phpMyAdmin**

1. Démarrez XAMPP et activez le service MySQL
2. Ouvrez phpMyAdmin (http://localhost/phpmyadmin)
3. Cliquez sur l'onglet "Importer" en haut
4. Cliquez sur "Choisir un fichier" et sélectionnez `database/java_db.sql`
5. Cliquez sur "Exécuter"

**Option C : Via ligne de commande MySQL**
```bash
mysql -u root -p < database/java_db.sql
```

**Option D : Fichiers séparés (si vous préférez)**

Si vous rencontrez des problèmes avec le fichier complet, vous pouvez exécuter les fichiers séparés dans l'ordre :
1. `database/01_create_database.sql` - Crée la base de données
2. `database/02_create_tables.sql` - Crée les tables (sélectionnez d'abord la base `java_db`)
3. `database/03_insert_data.sql` - Insère les données de démonstration (sélectionnez d'abord la base `java_db`)

### 2. Configuration de la connexion

Si votre mot de passe MySQL n'est pas vide, modifiez les constantes dans `DatabaseManager.java` :
```java
private static final String USER = "root";
private static final String PASSWORD = "votre_mot_de_passe";
```

### 3. Compilation et exécution

**Avec Maven :**
```bash
# Compiler le projet
mvn clean compile

# Exécuter l'application
mvn javafx:run
```

**Ou avec un IDE :**
- Importez le projet comme projet Maven
- Exécutez la classe `Main.java`

## Structure du projet

```
src/main/java/com/factusmart/signalement/
├── Main.java                          # Point d'entrée de l'application
├── model/
│   ├── Signalement.java               # Modèle de données pour les signalements
│   ├── Utilisateur.java               # Modèle de données pour les utilisateurs
│   └── Admin.java                     # Modèle pour les administrateurs
├── database/
│   └── DatabaseManager.java          # Gestionnaire de connexion et requêtes MySQL
└── ui/
    ├── PageAccueil.java               # Page d'accueil
    ├── FormulaireSignalement.java     # Formulaire de signalement
    ├── ListeSignalements.java         # Liste des signalements (citoyen)
    └── InterfaceAdmin.java            # Interface administrateur
```

## Fonctionnalités

### Interface Citoyenne

- **Page d'accueil** : Accès rapide aux fonctionnalités
- **Signaler un problème** :
  - Titre et description
  - Upload de photo
  - Saisie de localisation
  - Sélection de catégorie (Nids-de-poule, Éclairage, Déchets, Infrastructures, Fuites, Zones dangereuses)
- **Voir mes signalements** :
  - Tableau avec tous les signalements de l'utilisateur
  - Filtrage par catégorie et statut
  - Affichage des détails

### Interface Administrateur

- **Gestion des signalements** :
  - Vue de tous les signalements
  - Modification du statut (Reçu, En cours, Résolu)
  - Assignation à une équipe technique
  - Filtrage et tri

## Utilisateurs par défaut

- **Administrateur** : admin@ville.fr (rôle: admin)
- **Citoyen** : jean.dupont@email.com (rôle: citoyen)

## Technologies utilisées

- Java 11
- JavaFX 17
- MySQL 8.0
- Maven

## Notes

- Les photos sont stockées avec leur chemin absolu dans la base de données
- Pour la production, il serait recommandé de stocker les photos dans un dossier dédié et de sauvegarder uniquement le nom du fichier
- Un système d'authentification complet devrait être ajouté pour un déploiement en production

## Support

Pour toute question ou problème, vérifiez :
1. Que MySQL est bien démarré dans XAMPP
2. Que la base de données `java_db` existe
3. Que les identifiants de connexion sont corrects dans `DatabaseManager.java`

"# Projet-javaFX" 
