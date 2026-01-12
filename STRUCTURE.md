# Structure du Projet UrbanSignalementFX

## Architecture MVC avec JavaFX FXML

```
UrbanSignalementFX/
│
├── src/main/java/
│   ├── module-info.java                    # Configuration des modules Java
│   │
│   ├── application/
│   │   └── Main.java                      # Point d'entrée de l'application
│   │
│   ├── model/
│   │   ├── Signalement.java              # Modèle de données pour les signalements
│   │   ├── Utilisateur.java              # Modèle de données pour les utilisateurs
│   │   ├── Admin.java                    # Modèle pour les administrateurs
│   │   └── Statut.java                   # Enum pour les statuts (Reçu, En cours, Résolu)
│   │
│   ├── controller/
│   │   ├── HomeController.java            # Contrôleur de la page d'accueil
│   │   ├── AjouterSignalementController.java  # Contrôleur du formulaire de signalement
│   │   ├── MesSignalementsController.java     # Contrôleur de la liste des signalements
│   │   └── AdminController.java          # Contrôleur de l'interface administrateur
│   │
│   ├── service/
│   │   └── SignalementService.java       # Service pour la gestion des signalements (DAO)
│   │
│   └── util/
│       └── DataStore.java                # Utilitaire pour stocker l'utilisateur actuel
│
├── src/main/resources/
│   ├── fxml/
│   │   ├── home.fxml                     # Interface de la page d'accueil
│   │   ├── ajouter_signalement.fxml       # Interface du formulaire de signalement
│   │   ├── mes_signalements.fxml         # Interface de la liste des signalements
│   │   └── admin_dashboard.fxml          # Interface de l'administration
│   │
│   ├── css/
│   │   └── style.css                     # Feuille de style CSS pour JavaFX
│   │
│   └── images/
│       └── default.png                   # Image par défaut (placeholder)
│
├── database/
│   ├── java_db.sql                       # Script SQL principal
│   ├── 01_create_database.sql            # Création de la base de données
│   ├── 02_create_tables.sql              # Création des tables
│   └── 03_insert_data.sql                # Insertion des données de démo
│
├── pom.xml                               # Configuration Maven
├── README.md                             # Documentation principale
└── GUIDE_DEMARRAGE.md                    # Guide de démarrage rapide
```

## Séparation des responsabilités

### Model (Modèle)
- **Signalement** : Représente un signalement avec toutes ses propriétés
- **Utilisateur** : Représente un utilisateur (citoyen ou admin)
- **Admin** : Hérite de Utilisateur, représente un administrateur
- **Statut** : Enum pour les statuts des signalements

### View (Vue)
- **FXML Files** : Définissent la structure et le layout des interfaces
- **CSS** : Définit le style visuel de l'application

### Controller (Contrôleur)
- **HomeController** : Gère la navigation depuis la page d'accueil
- **AjouterSignalementController** : Gère le formulaire de création de signalement
- **MesSignalementsController** : Gère l'affichage et le filtrage des signalements utilisateur
- **AdminController** : Gère l'interface d'administration avec modification des statuts

### Service
- **SignalementService** : Singleton qui gère toutes les opérations de base de données
  - CRUD pour les signalements
  - CRUD pour les utilisateurs
  - Initialisation de la base de données

### Util
- **DataStore** : Singleton pour stocker l'utilisateur actuellement connecté

## Flux de données

1. **Utilisateur** → Interface FXML → **Controller** → **Service** → **Base de données MySQL**
2. **Base de données** → **Service** → **Controller** → **FXML** → **Utilisateur**

## Avantages de cette architecture

- ✅ **Séparation claire** : Modèle, Vue, Contrôleur sont séparés
- ✅ **Maintenabilité** : Code organisé et facile à modifier
- ✅ **Réutilisabilité** : Services et modèles réutilisables
- ✅ **Testabilité** : Chaque composant peut être testé indépendamment
- ✅ **Scalabilité** : Facile d'ajouter de nouvelles fonctionnalités

