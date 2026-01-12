package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Utilisateur;
import service.SignalementService;
import util.DataStore;

public class LoginController {
    
    @FXML
    private TextField txtEmail;
    
    @FXML
    private PasswordField txtPassword;
    
    @FXML
    private Button btnConnexion;
    
    @FXML
    private Button btnInscription;
    
    @FXML
    private Label labelMessage;
    
    private SignalementService service;
    
    @FXML
    private void initialize() {
        service = SignalementService.getInstance();
        // Permettre la connexion avec Enter
        txtPassword.setOnAction(e -> handleConnexion());
    }
    
    @FXML
    private void handleConnexion() {
        String email = txtEmail.getText().trim();
        // Note: Pour la démo, on accepte n'importe quel mot de passe (ou vide)
        // En production, il faudrait vérifier le mot de passe hashé
        @SuppressWarnings("unused")
        String password = txtPassword.getText();
        
        // Validation
        if (email.isEmpty()) {
            afficherMessage("Veuillez saisir votre email", true);
            txtEmail.requestFocus();
            return;
        }
        
        // Chercher l'utilisateur dans la base de données
        Utilisateur utilisateur = service.getUtilisateurByEmail(email);
        
        if (utilisateur == null) {
            // Si l'utilisateur n'existe pas, on peut le créer automatiquement
            // ou afficher un message d'erreur
            afficherMessage("Email non trouvé. Voulez-vous créer un compte ?", true);
            return;
        }
        
        // Connexion réussie
        DataStore.getInstance().setUtilisateurActuel(utilisateur);
        
        // Rediriger selon le rôle
        try {
            Stage stage = (Stage) btnConnexion.getScene().getWindow();
            
            if (utilisateur.isAdmin()) {
                // Redirection directe vers l'interface admin
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin_dashboard.fxml"));
                Parent root = loader.load();
                stage.setScene(new Scene(root, 900, 650));
                stage.setTitle("Interface Administrateur - Plateforme de Signalement Urbain");
            } else {
                // Redirection vers la page d'accueil pour les citoyens
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/home.fxml"));
                Parent root = loader.load();
                stage.setScene(new Scene(root, 800, 600));
                stage.setTitle("Plateforme de Signalement Urbain - FactuSmart");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Erreur lors de la connexion: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleInscription() {
        String email = txtEmail.getText().trim();
        // Note: Le mot de passe n'est pas encore stocké en base (pour la démo)
        @SuppressWarnings("unused")
        String password = txtPassword.getText();
        
        if (email.isEmpty()) {
            afficherMessage("Veuillez saisir un email", true);
            txtEmail.requestFocus();
            return;
        }
        
        // Vérifier si l'utilisateur existe déjà
        Utilisateur existant = service.getUtilisateurByEmail(email);
        if (existant != null) {
            afficherMessage("Cet email est déjà utilisé. Connectez-vous plutôt.", true);
            return;
        }
        
        // Créer un nouvel utilisateur (par défaut citoyen)
        Utilisateur nouvelUtilisateur = new Utilisateur();
        nouvelUtilisateur.setEmail(email);
        nouvelUtilisateur.setNom(email.split("@")[0]); // Utiliser la partie avant @ comme nom
        nouvelUtilisateur.setRole("citoyen");
        
        int userId = service.createUtilisateur(nouvelUtilisateur);
        if (userId > 0) {
            nouvelUtilisateur.setId(userId);
            DataStore.getInstance().setUtilisateurActuel(nouvelUtilisateur);
            
            showAlert("Succès", "Compte créé avec succès ! Bienvenue !", Alert.AlertType.INFORMATION);
            
            // Rediriger vers la page d'accueil (les nouveaux comptes sont toujours citoyens)
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/home.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) btnInscription.getScene().getWindow();
                stage.setScene(new Scene(root, 800, 600));
                stage.setTitle("Plateforme de Signalement Urbain - FactuSmart");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            afficherMessage("Erreur lors de la création du compte", true);
        }
    }
    
    private void afficherMessage(String message, boolean erreur) {
        labelMessage.setText(message);
        labelMessage.setVisible(true);
        if (erreur) {
            labelMessage.setStyle("-fx-text-fill: #f44336; -fx-font-size: 12px;");
        } else {
            labelMessage.setStyle("-fx-text-fill: #4CAF50; -fx-font-size: 12px;");
        }
    }
    
    private void showAlert(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

