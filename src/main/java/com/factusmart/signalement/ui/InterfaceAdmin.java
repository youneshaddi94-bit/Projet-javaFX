package com.factusmart.signalement.ui;

import com.factusmart.signalement.model.Signalement;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class InterfaceAdmin {
    private Scene scene;
    private TableView<Signalement> table;
    private ObservableList<Signalement> signalements;
    private ComboBox<String> filtreCategorie;
    private ComboBox<String> filtreStatut;
    private ComboBox<String> statutCombo;
    private TextField equipeField;
    private Signalement signalementSelectionne;
    private Runnable onRetour;
    private Runnable onUpdateSignalement;

    public InterfaceAdmin() {
        createUI();
    }

    private void createUI() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Titre
        Label titre = new Label("Interface Administrateur - Gestion des Signalements");
        titre.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        BorderPane.setAlignment(titre, Pos.CENTER);
        root.setTop(titre);

        // Filtres
        HBox filtres = new HBox(15);
        filtres.setAlignment(Pos.CENTER);
        filtres.setPadding(new Insets(15));

        Label labelCategorie = new Label("Filtrer par catégorie :");
        filtreCategorie = new ComboBox<>();
        filtreCategorie.getItems().addAll("Toutes", "Nids-de-poule", "Éclairage", "Déchets", 
                                         "Infrastructures", "Fuites", "Zones dangereuses");
        filtreCategorie.setValue("Toutes");
        filtreCategorie.setOnAction(e -> appliquerFiltres());

        Label labelStatut = new Label("Filtrer par statut :");
        filtreStatut = new ComboBox<>();
        filtreStatut.getItems().addAll("Tous", "Reçu", "En cours", "Résolu");
        filtreStatut.setValue("Tous");
        filtreStatut.setOnAction(e -> appliquerFiltres());

        Button btnReset = new Button("Réinitialiser");
        btnReset.setOnAction(e -> reinitialiserFiltres());

        filtres.getChildren().addAll(labelCategorie, filtreCategorie, labelStatut, filtreStatut, btnReset);

        // Table
        table = new TableView<>();
        signalements = FXCollections.observableArrayList();

        TableColumn<Signalement, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Signalement, String> colTitre = new TableColumn<>("Titre");
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colTitre.setPrefWidth(200);

        TableColumn<Signalement, String> colDescription = new TableColumn<>("Description");
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colDescription.setPrefWidth(250);

        TableColumn<Signalement, String> colCategorie = new TableColumn<>("Catégorie");
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colCategorie.setPrefWidth(120);

        TableColumn<Signalement, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setPrefWidth(100);

        TableColumn<Signalement, String> colLocalisation = new TableColumn<>("Localisation");
        colLocalisation.setCellValueFactory(new PropertyValueFactory<>("localisation"));
        colLocalisation.setPrefWidth(200);

        TableColumn<Signalement, String> colEquipe = new TableColumn<>("Équipe");
        colEquipe.setCellValueFactory(new PropertyValueFactory<>("equipeTechnique"));
        colEquipe.setPrefWidth(150);

        TableColumn<Signalement, String> colDate = new TableColumn<>("Date création");
        colDate.setCellValueFactory(cellData -> {
            Signalement s = cellData.getValue();
            if (s.getDateCreation() != null) {
                return javafx.beans.binding.Bindings.createStringBinding(() ->
                    s.getDateCreation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                );
            }
            return javafx.beans.binding.Bindings.createStringBinding(() -> "");
        });
        colDate.setPrefWidth(150);

        table.getColumns().addAll(colId, colTitre, colDescription, colCategorie, colStatut, 
                                 colLocalisation, colEquipe, colDate);
        table.setItems(signalements);

        // Sélection d'un signalement
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            signalementSelectionne = newVal;
            if (newVal != null) {
                statutCombo.setValue(newVal.getStatut());
                equipeField.setText(newVal.getEquipeTechnique() != null ? newVal.getEquipeTechnique() : "");
            }
        });

        // Formulaire de modification
        VBox formulaire = new VBox(15);
        formulaire.setPadding(new Insets(20));
        formulaire.setStyle("-fx-background-color: #f0f0f0;");

        Label labelForm = new Label("Modifier le signalement sélectionné :");
        labelForm.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        Label labelStatutForm = new Label("Statut :");
        statutCombo = new ComboBox<>();
        statutCombo.getItems().addAll("Reçu", "En cours", "Résolu");
        statutCombo.setPrefWidth(200);

        Label labelEquipe = new Label("Équipe technique :");
        equipeField = new TextField();
        equipeField.setPrefWidth(200);
        equipeField.setPromptText("Ex: Équipe Voirie");

        grid.add(labelStatutForm, 0, 0);
        grid.add(statutCombo, 1, 0);
        grid.add(labelEquipe, 0, 1);
        grid.add(equipeField, 1, 1);

        Button btnSauvegarder = new Button("Sauvegarder les modifications");
        btnSauvegarder.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnSauvegarder.setOnAction(e -> sauvegarderModifications());

        formulaire.getChildren().addAll(labelForm, grid, btnSauvegarder);

        VBox centerBox = new VBox(10, filtres, table, formulaire);
        root.setCenter(centerBox);

        // Bouton retour
        HBox boutons = new HBox();
        boutons.setAlignment(Pos.CENTER);
        boutons.setPadding(new Insets(20));

        Button btnRetour = new Button("Retour");
        btnRetour.setPrefWidth(150);
        btnRetour.setPrefHeight(40);
        btnRetour.setOnAction(e -> {
            if (onRetour != null) onRetour.run();
        });

        boutons.getChildren().add(btnRetour);
        root.setBottom(boutons);

        this.scene = new Scene(root, 1200, 800);
    }

    public void chargerSignalements(List<Signalement> signalementsList) {
        signalements.clear();
        signalements.addAll(signalementsList);
        appliquerFiltres();
    }

    private void appliquerFiltres() {
        ObservableList<Signalement> filtered = FXCollections.observableArrayList();
        String categorie = filtreCategorie.getValue();
        String statut = filtreStatut.getValue();

        for (Signalement s : signalements) {
            boolean matchCategorie = categorie == null || categorie.equals("Toutes") || 
                                    s.getCategorie().equals(categorie);
            boolean matchStatut = statut == null || statut.equals("Tous") || 
                                 s.getStatut().equals(statut);
            
            if (matchCategorie && matchStatut) {
                filtered.add(s);
            }
        }

        table.setItems(filtered);
    }

    private void reinitialiserFiltres() {
        filtreCategorie.setValue("Toutes");
        filtreStatut.setValue("Tous");
        table.setItems(signalements);
    }

    private void sauvegarderModifications() {
        if (signalementSelectionne == null) {
            showAlert("Erreur", "Veuillez sélectionner un signalement");
            return;
        }

        if (statutCombo.getValue() == null) {
            showAlert("Erreur", "Veuillez sélectionner un statut");
            return;
        }

        signalementSelectionne.setStatut(statutCombo.getValue());
        signalementSelectionne.setEquipeTechnique(equipeField.getText().trim());

        if (onUpdateSignalement != null) {
            onUpdateSignalement.run();
        }

        showAlert("Succès", "Signalement mis à jour avec succès");
    }

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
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

    public void setOnUpdateSignalement(Runnable handler) {
        this.onUpdateSignalement = handler;
    }

    public Signalement getSignalementSelectionne() {
        return signalementSelectionne;
    }
}

