package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.Utilisateur;
import util.DataStore;

public class HomeController {
    
    @FXML
    private Label labelBienvenue;
    
    @FXML
    private Button btnSignaler;
    
    @FXML
    private Button btnMesSignalements;
    
    @FXML
    private Button btnAdmin;
    
    @FXML
    private Button btnDeconnexion;
    
    @FXML
    private void initialize() {
        Utilisateur user = DataStore.getInstance().getUtilisateurActuel();
        if (user != null) {
            labelBienvenue.setText("Bienvenue, " + user.getNom() + " !");
            
            // Si l'utilisateur est admin, il ne devrait pas être sur cette page
            // Rediriger vers l'interface admin
            if (user.isAdmin()) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin_dashboard.fxml"));
                    Parent root = loader.load();
                    Stage stage = (Stage) labelBienvenue.getScene().getWindow();
                    stage.setScene(new Scene(root, 900, 650));
                    stage.setTitle("Interface Administrateur - Plateforme de Signalement Urbain");
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return;
            }
            
            // Pour les citoyens, masquer le bouton admin
            btnAdmin.setVisible(false);
            btnAdmin.setManaged(false);
        } else {
            // Si pas d'utilisateur connecté, rediriger vers login
            handleDeconnexion();
        }
    }
    
    @FXML
    private void handleDeconnexion() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Déconnexion");
        confirmAlert.setHeaderText("Voulez-vous vous déconnecter ?");
        confirmAlert.setContentText("Vous devrez vous reconnecter pour accéder à nouveau.");
        
        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            DataStore.getInstance().setUtilisateurActuel(null);
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) btnDeconnexion.getScene().getWindow();
                stage.setScene(new Scene(root, 600, 700));
                stage.setTitle("Connexion - Plateforme de Signalement Urbain");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    @FXML
    private void handleSignalerProbleme() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ajouter_signalement.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnSignaler.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleVoirSignalements() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/mes_signalements.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnMesSignalements.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleInterfaceAdmin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin_dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnAdmin.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

