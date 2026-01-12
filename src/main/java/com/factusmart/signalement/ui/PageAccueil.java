package com.factusmart.signalement.ui;

import com.factusmart.signalement.model.Utilisateur;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PageAccueil {
    private Scene scene;
    private Utilisateur utilisateur;
    private Runnable onSignalerProbleme;
    private Runnable onVoirSignalements;
    private Runnable onInterfaceAdmin;

    public PageAccueil(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        createUI();
    }

    private void createUI() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(40));

        // Titre
        Label titre = new Label("Plateforme de Signalement Urbain");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        BorderPane.setAlignment(titre, Pos.CENTER);
        root.setTop(titre);

        // Contenu central
        VBox contenu = new VBox(30);
        contenu.setAlignment(Pos.CENTER);
        contenu.setPadding(new Insets(40));

        Label bienvenue = new Label("Bienvenue, " + utilisateur.getNom() + " !");
        bienvenue.setFont(Font.font("Arial", FontWeight.NORMAL, 18));

        // Boutons pour citoyen
        if (!utilisateur.isAdmin()) {
            Button btnSignaler = new Button("Signaler un problème");
            btnSignaler.setPrefWidth(300);
            btnSignaler.setPrefHeight(50);
            btnSignaler.setStyle("-fx-font-size: 16px; -fx-background-color: #4CAF50; -fx-text-fill: white;");
            btnSignaler.setOnAction(e -> {
                if (onSignalerProbleme != null) onSignalerProbleme.run();
            });

            Button btnVoirSignalements = new Button("Voir mes signalements");
            btnVoirSignalements.setPrefWidth(300);
            btnVoirSignalements.setPrefHeight(50);
            btnVoirSignalements.setStyle("-fx-font-size: 16px; -fx-background-color: #2196F3; -fx-text-fill: white;");
            btnVoirSignalements.setOnAction(e -> {
                if (onVoirSignalements != null) onVoirSignalements.run();
            });

            contenu.getChildren().addAll(bienvenue, btnSignaler, btnVoirSignalements);
        } else {
            // Bouton pour admin
            Label labelAdmin = new Label("Interface Administrateur");
            labelAdmin.setFont(Font.font("Arial", FontWeight.BOLD, 16));

            Button btnAdmin = new Button("Gérer les signalements");
            btnAdmin.setPrefWidth(300);
            btnAdmin.setPrefHeight(50);
            btnAdmin.setStyle("-fx-font-size: 16px; -fx-background-color: #FF9800; -fx-text-fill: white;");
            btnAdmin.setOnAction(e -> {
                if (onInterfaceAdmin != null) onInterfaceAdmin.run();
            });

            contenu.getChildren().addAll(bienvenue, labelAdmin, btnAdmin);
        }

        root.setCenter(contenu);

        this.scene = new Scene(root, 800, 600);
    }

    public Scene getScene() {
        return scene;
    }

    public void setOnSignalerProbleme(Runnable handler) {
        this.onSignalerProbleme = handler;
    }

    public void setOnVoirSignalements(Runnable handler) {
        this.onVoirSignalements = handler;
    }

    public void setOnInterfaceAdmin(Runnable handler) {
        this.onInterfaceAdmin = handler;
    }
}

