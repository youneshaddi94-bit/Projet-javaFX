package com.factusmart.signalement.ui;

import com.factusmart.signalement.model.Signalement;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class FormulaireSignalement {
    private Scene scene;
    private TextField titreField;
    private TextArea descriptionArea;
    private TextField localisationField;
    private ComboBox<String> categorieCombo;
    private Label photoLabel;
    private String photoPath;
    private Runnable onRetour;
    private Runnable onEnregistrer;

    public FormulaireSignalement() {
        createUI();
    }

    private void createUI() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Titre
        Label titre = new Label("Signaler un problème");
        titre.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        BorderPane.setAlignment(titre, Pos.CENTER);
        root.setTop(titre);

        // Formulaire
        GridPane formulaire = new GridPane();
        formulaire.setAlignment(Pos.CENTER);
        formulaire.setHgap(10);
        formulaire.setVgap(15);
        formulaire.setPadding(new Insets(30));

        // Titre du problème
        Label labelTitre = new Label("Titre du problème :");
        titreField = new TextField();
        titreField.setPrefWidth(400);
        formulaire.add(labelTitre, 0, 0);
        formulaire.add(titreField, 1, 0);

        // Description
        Label labelDescription = new Label("Description :");
        descriptionArea = new TextArea();
        descriptionArea.setPrefRowCount(5);
        descriptionArea.setPrefWidth(400);
        formulaire.add(labelDescription, 0, 1);
        formulaire.add(descriptionArea, 1, 1);

        // Localisation
        Label labelLocalisation = new Label("Localisation :");
        localisationField = new TextField();
        localisationField.setPrefWidth(400);
        localisationField.setPromptText("Ex: Rue de la République, 75001 Paris");
        formulaire.add(labelLocalisation, 0, 2);
        formulaire.add(localisationField, 1, 2);

        // Catégorie
        Label labelCategorie = new Label("Catégorie :");
        categorieCombo = new ComboBox<>();
        categorieCombo.getItems().addAll(
                "Nids-de-poule",
                "Éclairage",
                "Déchets",
                "Infrastructures",
                "Fuites",
                "Zones dangereuses"
        );
        categorieCombo.setPrefWidth(400);
        formulaire.add(labelCategorie, 0, 3);
        formulaire.add(categorieCombo, 1, 3);

        // Photo
        Label labelPhoto = new Label("Photo :");
        photoLabel = new Label("Aucune photo sélectionnée");
        Button btnPhoto = new Button("Choisir une photo");
        btnPhoto.setOnAction(e -> choisirPhoto());
        HBox photoBox = new HBox(10, photoLabel, btnPhoto);
        photoBox.setAlignment(Pos.CENTER_LEFT);
        formulaire.add(labelPhoto, 0, 4);
        formulaire.add(photoBox, 1, 4);

        root.setCenter(formulaire);

        // Boutons
        HBox boutons = new HBox(20);
        boutons.setAlignment(Pos.CENTER);
        boutons.setPadding(new Insets(20));

        Button btnRetour = new Button("Retour");
        btnRetour.setPrefWidth(150);
        btnRetour.setPrefHeight(40);
        btnRetour.setStyle("-fx-font-size: 14px;");
        btnRetour.setOnAction(e -> {
            if (onRetour != null) onRetour.run();
        });

        Button btnEnvoyer = new Button("Envoyer");
        btnEnvoyer.setPrefWidth(150);
        btnEnvoyer.setPrefHeight(40);
        btnEnvoyer.setStyle("-fx-font-size: 14px; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnEnvoyer.setOnAction(e -> envoyerSignalement());

        boutons.getChildren().addAll(btnRetour, btnEnvoyer);
        root.setBottom(boutons);

        this.scene = new Scene(root, 700, 600);
    }

    private void choisirPhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        
        Stage stage = (Stage) scene.getWindow();
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            photoPath = file.getAbsolutePath();
            photoLabel.setText(file.getName());
        }
    }

    private void envoyerSignalement() {
        if (titreField.getText().trim().isEmpty()) {
            showAlert("Erreur", "Veuillez saisir un titre");
            return;
        }
        if (categorieCombo.getValue() == null) {
            showAlert("Erreur", "Veuillez sélectionner une catégorie");
            return;
        }

        if (onEnregistrer != null) {
            onEnregistrer.run();
        }
    }

    public Signalement getSignalement(int utilisateurId) {
        Signalement signalement = new Signalement();
        signalement.setUtilisateurId(utilisateurId);
        signalement.setTitre(titreField.getText().trim());
        signalement.setDescription(descriptionArea.getText().trim());
        signalement.setLocalisation(localisationField.getText().trim());
        signalement.setCategorie(categorieCombo.getValue());
        signalement.setPhotoPath(photoPath != null ? photoPath : "");
        return signalement;
    }

    public void reset() {
        titreField.clear();
        descriptionArea.clear();
        localisationField.clear();
        categorieCombo.setValue(null);
        photoLabel.setText("Aucune photo sélectionnée");
        photoPath = null;
    }

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public Scene getScene() {
        return scene;
    }

    public void setOnRetour(Runnable handler) {
        this.onRetour = handler;
    }

    public void setOnEnregistrer(Runnable handler) {
        this.onEnregistrer = handler;
    }
}

