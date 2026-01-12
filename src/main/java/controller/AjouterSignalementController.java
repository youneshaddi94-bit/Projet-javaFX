package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Signalement;
import service.SignalementService;
import util.DataStore;

import java.io.File;

public class AjouterSignalementController {
    
    @FXML
    private TextField txtTitre;
    
    @FXML
    private TextArea txtDescription;
    
    @FXML
    private TextField txtLocalisation;
    
    @FXML
    private ComboBox<String> comboCategorie;
    
    @FXML
    private Label labelPhoto;
    
    @FXML
    private Button btnChoisirPhoto;
    
    @FXML
    private Button btnRetour;
    
    @FXML
    private Button btnEnvoyer;
    
    private String photoPath;
    
    @FXML
    private void initialize() {
        comboCategorie.getItems().addAll(
            "Nids-de-poule",
            "Éclairage",
            "Déchets",
            "Infrastructures",
            "Fuites",
            "Zones dangereuses"
        );
    }
    
    @FXML
    private void handleChoisirPhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une photo");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        
        Stage stage = (Stage) btnChoisirPhoto.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            photoPath = file.getAbsolutePath();
            labelPhoto.setText(file.getName());
        }
    }
    
    @FXML
    private void handleEnvoyer() {
        // Validation
        if (txtTitre.getText().trim().isEmpty()) {
            showAlert("Erreur", "Veuillez saisir un titre pour le problème", Alert.AlertType.WARNING);
            txtTitre.requestFocus();
            return;
        }
        if (txtLocalisation.getText().trim().isEmpty()) {
            showAlert("Erreur", "Veuillez saisir une localisation", Alert.AlertType.WARNING);
            txtLocalisation.requestFocus();
            return;
        }
        if (comboCategorie.getValue() == null) {
            showAlert("Erreur", "Veuillez sélectionner une catégorie", Alert.AlertType.WARNING);
            comboCategorie.requestFocus();
            return;
        }
        
        // Désactiver le bouton pendant l'envoi
        btnEnvoyer.setDisable(true);
        btnEnvoyer.setText("Envoi en cours...");
        
        try {
            Signalement signalement = new Signalement();
            signalement.setUtilisateurId(DataStore.getInstance().getUtilisateurActuel().getId());
            signalement.setTitre(txtTitre.getText().trim());
            signalement.setDescription(txtDescription.getText().trim());
            signalement.setLocalisation(txtLocalisation.getText().trim());
            signalement.setCategorie(comboCategorie.getValue());
            signalement.setPhotoPath(photoPath != null ? photoPath : "");
            
            SignalementService service = SignalementService.getInstance();
            int signalementId = service.createSignalement(signalement);
            
            if (signalementId > 0) {
                showAlert("Succès", "✅ Signalement enregistré avec succès !\n\nVotre signalement a été transmis aux services municipaux.", Alert.AlertType.INFORMATION);
                // Réinitialiser le formulaire
                txtTitre.clear();
                txtDescription.clear();
                txtLocalisation.clear();
                comboCategorie.setValue(null);
                labelPhoto.setText("Aucune photo sélectionnée");
                photoPath = null;
                handleRetour();
            } else {
                showAlert("Erreur", "❌ Erreur lors de l'enregistrement du signalement.\nVeuillez réessayer.", Alert.AlertType.ERROR);
            }
        } finally {
            btnEnvoyer.setDisable(false);
            btnEnvoyer.setText("✓ Envoyer le signalement");
        }
    }
    
    @FXML
    private void handleRetour() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/home.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnRetour.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void showAlert(String titre, String message) {
        showAlert(titre, message, Alert.AlertType.INFORMATION);
    }
    
    private void showAlert(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

