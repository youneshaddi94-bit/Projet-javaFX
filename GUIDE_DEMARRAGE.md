# Guide de Démarrage Rapide - Plateforme de Signalement Urbain

## ✅ Vérifications Préalables

1. **Base de données créée** ✓ (Vous avez déjà exécuté le script SQL)
2. **XAMPP MySQL actif** - Assurez-vous que le service MySQL est démarré dans XAMPP
3. **Java JDK 11+ installé** - Vérifiez avec `java -version`
4. **Maven installé** - Vérifiez avec `mvn -version`

## ⚠️ Correction Importante dans pom.xml

**AVANT de compiler**, vous devez corriger la ligne 13 du fichier `pom.xml` :

**Remplacez :**
```xml
    <n>Signalement Urbain</n>
```

**Par :**
```xml
    <name>Signalement Urbain</name>
```

Cette correction est nécessaire pour que Maven puisse compiler le projet correctement.

## 🚀 Lancement de l'Application

### Méthode 1 : Avec Maven (Recommandé)

```bash
# 1. Télécharger les dépendances et compiler
mvn clean compile

# 2. Lancer l'application
mvn javafx:run
```

### Méthode 2 : Avec un IDE (IntelliJ IDEA, Eclipse, NetBeans)

1. Importez le projet comme projet Maven
2. Attendez que Maven télécharge les dépendances
3. Exécutez la classe `Main.java` (com.factusmart.signalement.Main)

### Méthode 3 : Créer un JAR exécutable

```bash
# Compiler et créer le JAR
mvn clean package

# Le JAR sera créé dans target/signalement-urbain-1.0.0.jar
# Pour l'exécuter :
java --module-path <chemin-vers-javafx-sdk/lib> --add-modules javafx.controls,javafx.fxml -jar target/signalement-urbain-1.0.0.jar
```

## 🔧 Configuration de la Connexion MySQL

Si votre MySQL a un mot de passe, modifiez le fichier :
`src/main/java/com/factusmart/signalement/database/DatabaseManager.java`

Ligne 15-17 :
```java
private static final String URL = "jdbc:mysql://localhost:3306/java_db?useSSL=false&serverTimezone=UTC";
private static final String USER = "root";
private static final String PASSWORD = "";  // Mettez votre mot de passe ici si nécessaire
```

## 📋 Utilisateurs par Défaut

L'application crée automatiquement ces utilisateurs au premier lancement :

- **Administrateur** : admin@ville.fr (rôle: admin)
- **Citoyen** : jean.dupont@email.com (rôle: citoyen)

## 🎯 Fonctionnalités Disponibles

### Interface Citoyenne
- ✅ Signaler un problème avec photo
- ✅ Voir ses signalements
- ✅ Filtrer par catégorie et statut

### Interface Administrateur
- ✅ Voir tous les signalements
- ✅ Modifier le statut (Reçu, En cours, Résolu)
- ✅ Assigner une équipe technique
- ✅ Filtrer et trier les signalements

## 🐛 Dépannage

### Erreur : "Driver MySQL non trouvé"
- Vérifiez que Maven a bien téléchargé les dépendances : `mvn dependency:resolve`

### Erreur : "Cannot connect to MySQL"
- Vérifiez que XAMPP MySQL est démarré
- Vérifiez que la base de données `java_db` existe
- Vérifiez les identifiants dans `DatabaseManager.java`

### Erreur : "JavaFX runtime components are missing"
- Assurez-vous d'utiliser Java 11+ avec JavaFX inclus
- Ou utilisez `mvn javafx:run` qui gère automatiquement JavaFX

## 📝 Structure du Projet

```
javaYOU/
├── pom.xml                          # Configuration Maven
├── src/main/java/com/factusmart/signalement/
│   ├── Main.java                    # Point d'entrée
│   ├── model/                       # Modèles de données
│   ├── database/                    # Gestionnaire DB
│   └── ui/                          # Interfaces JavaFX
└── database/
    └── java_db.sql                  # Script SQL (déjà exécuté)
```

## ✨ Le projet est maintenant prêt !

Une fois la correction du `pom.xml` effectuée, vous pouvez lancer l'application et commencer à utiliser la plateforme de signalement urbain.

