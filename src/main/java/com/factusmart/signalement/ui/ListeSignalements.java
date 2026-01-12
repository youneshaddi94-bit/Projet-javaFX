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
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class ListeSignalements {
    private Scene scene;
    private TableView<Signalement> table;
    private ObservableList<Signalement> signalements;
    private ComboBox<String> filtreCategorie;
    private ComboBox<String> filtreStatut;
    private Runnable onRetour;

    public ListeSignalements() {
        createUI();
    }

    private void createUI() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Titre
        Label titre = new Label("Mes signalements");
        titre.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        BorderPane.setAlignment(titre, Pos.CENTER);
        root.setTop(titre);

        // Filtres
        HBox filtres = new HBox(15);
        filtres.setAlignment(Pos.CENTER);
        filtres.setPadding(new Insets(15));

        Label labelCategorie = new Label("Catégorie :");
        filtreCategorie = new ComboBox<>();
        filtreCategorie.getItems().addAll("Toutes", "Nids-de-poule", "Éclairage", "Déchets", 
                                         "Infrastructures", "Fuites", "Zones dangereuses");
        filtreCategorie.setValue("Toutes");
        filtreCategorie.setOnAction(e -> appliquerFiltres());

        Label labelStatut = new Label("Statut :");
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

        TableColumn<Signalement, String> colTitre = new TableColumn<>("Titre");
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colTitre.setPrefWidth(200);

        TableColumn<Signalement, String> colCategorie = new TableColumn<>("Catégorie");
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colCategorie.setPrefWidth(150);

        TableColumn<Signalement, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setPrefWidth(100);

        TableColumn<Signalement, String> colLocalisation = new TableColumn<>("Localisation");
        colLocalisation.setCellValueFactory(new PropertyValueFactory<>("localisation"));
        colLocalisation.setPrefWidth(200);

        TableColumn<Signalement, String> colDate = new TableColumn<>("Date");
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

        table.getColumns().addAll(colTitre, colCategorie, colStatut, colLocalisation, colDate);
        table.setItems(signalements);

        // Détails du signalement sélectionné
        VBox details = new VBox(10);
        details.setPadding(new Insets(15));
        details.setStyle("-fx-background-color: #f0f0f0;");

        Label labelDetails = new Label("Détails du signalement sélectionné :");
        labelDetails.setStyle("-fx-font-weight: bold;");
        TextArea detailsArea = new TextArea();
        detailsArea.setEditable(false);
        detailsArea.setPrefRowCount(4);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                StringBuilder sb = new StringBuilder();
                sb.append("Description: ").append(newVal.getDescription()).append("\n");
                if (newVal.getPhotoPath() != null && !newVal.getPhotoPath().isEmpty()) {
                    sb.append("Photo: ").append(newVal.getPhotoPath()).append("\n");
                }
                if (newVal.getDateCreation() != null) {
                    sb.append("Date de création: ")
                      .append(newVal.getDateCreation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                }
                detailsArea.setText(sb.toString());
            }
        });

        details.getChildren().addAll(labelDetails, detailsArea);

        VBox centerBox = new VBox(10, filtres, table, details);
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

        this.scene = new Scene(root, 900, 700);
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

    public Scene getScene() {
        return scene;
    }

    public void setOnRetour(Runnable handler) {
        this.onRetour = handler;
    }
}

