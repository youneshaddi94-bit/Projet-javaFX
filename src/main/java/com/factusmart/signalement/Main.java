package com.factusmart.signalement;

import com.factusmart.signalement.database.DatabaseManager;
import com.factusmart.signalement.model.Signalement;
import com.factusmart.signalement.model.Utilisateur;
import com.factusmart.signalement.ui.*;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    private Stage primaryStage;
    private DatabaseManager dbManager;
    private Utilisateur utilisateurActuel;
    
    // Interfaces
    private PageAccueil pageAccueil;
    private FormulaireSignalement formulaireSignalement;
    private ListeSignalements listeSignalements;
    private InterfaceAdmin interfaceAdmin;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // Initialiser la base de données
        dbManager = new DatabaseManager();
        dbManager.initializeDatabase();
        
        // Créer un utilisateur citoyen par défaut pour la démo
        utilisateurActuel = creerUtilisateurDemo();
        
        // Initialiser les interfaces
        initialiserInterfaces();
        
        // Afficher la page d'accueil
        afficherPageAccueil();
        
        primaryStage.setTitle("Plateforme de Signalement Urbain - FactuSmart");
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    private Utilisateur creerUtilisateurDemo() {
        // Pour la démo, on crée un utilisateur citoyen
        // En production, il faudrait un système de connexion
        Utilisateur user = new Utilisateur("Jean Dupont", "jean.dupont@email.com", "citoyen");
        int userId = dbManager.createUtilisateur(user);
        if (userId > 0) {
            user.setId(userId);
        } else {
            // Si l'utilisateur existe déjà, on le récupère
            user.setId(1); // Pour la démo
        }
        return user;
    }

    private void initialiserInterfaces() {
        // Page d'accueil
        pageAccueil = new PageAccueil(utilisateurActuel);
        pageAccueil.setOnSignalerProbleme(this::afficherFormulaireSignalement);
        pageAccueil.setOnVoirSignalements(this::afficherListeSignalements);
        pageAccueil.setOnInterfaceAdmin(this::afficherInterfaceAdmin);

        // Formulaire de signalement
        formulaireSignalement = new FormulaireSignalement();
        formulaireSignalement.setOnRetour(this::afficherPageAccueil);
        formulaireSignalement.setOnEnregistrer(this::enregistrerSignalement);

        // Liste des signalements
        listeSignalements = new ListeSignalements();
        listeSignalements.setOnRetour(this::afficherPageAccueil);

        // Interface admin
        interfaceAdmin = new InterfaceAdmin();
        interfaceAdmin.setOnRetour(this::afficherPageAccueil);
        interfaceAdmin.setOnUpdateSignalement(this::mettreAJourSignalement);
    }

    private void afficherPageAccueil() {
        primaryStage.setScene(pageAccueil.getScene());
    }

    private void afficherFormulaireSignalement() {
        formulaireSignalement.reset();
        primaryStage.setScene(formulaireSignalement.getScene());
    }

    private void afficherListeSignalements() {
        java.util.List<Signalement> signalements = dbManager.getSignalementsByUtilisateur(utilisateurActuel.getId());
        listeSignalements.chargerSignalements(signalements);
        primaryStage.setScene(listeSignalements.getScene());
    }

    private void afficherInterfaceAdmin() {
        // Vérifier si l'utilisateur est admin
        if (!utilisateurActuel.isAdmin()) {
            // Pour la démo, on peut créer un admin
            Utilisateur admin = new Utilisateur("Admin", "admin@ville.fr", "admin");
            int adminId = dbManager.createUtilisateur(admin);
            if (adminId > 0) {
                admin.setId(adminId);
            }
            utilisateurActuel = admin;
            // Recréer la page d'accueil avec le nouvel utilisateur
            pageAccueil = new PageAccueil(utilisateurActuel);
            pageAccueil.setOnSignalerProbleme(this::afficherFormulaireSignalement);
            pageAccueil.setOnVoirSignalements(this::afficherListeSignalements);
            pageAccueil.setOnInterfaceAdmin(this::afficherInterfaceAdmin);
        }
        
        java.util.List<Signalement> tousSignalements = dbManager.getAllSignalements();
        interfaceAdmin.chargerSignalements(tousSignalements);
        primaryStage.setScene(interfaceAdmin.getScene());
    }

    private void enregistrerSignalement() {
        Signalement signalement = formulaireSignalement.getSignalement(utilisateurActuel.getId());
        int signalementId = dbManager.createSignalement(signalement);
        
        if (signalementId > 0) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText(null);
            alert.setContentText("Signalement enregistré avec succès !");
            alert.showAndWait();
            afficherPageAccueil();
        } else {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Erreur lors de l'enregistrement du signalement.");
            alert.showAndWait();
        }
    }

    private void mettreAJourSignalement() {
        Signalement signalement = interfaceAdmin.getSignalementSelectionne();
        if (signalement != null) {
            dbManager.updateSignalement(signalement);
            // Rafraîchir la liste
            java.util.List<Signalement> tousSignalements = dbManager.getAllSignalements();
            interfaceAdmin.chargerSignalements(tousSignalements);
        }
    }

    @Override
    public void stop() {
        if (dbManager != null) {
            dbManager.closeConnection();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

