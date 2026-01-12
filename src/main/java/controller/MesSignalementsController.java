package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.application.Platform;
import javafx.stage.Stage;
import model.Signalement;
import service.SignalementService;
import util.DataStore;

import java.time.format.DateTimeFormatter;

public class MesSignalementsController implements Initializable {
    
    @FXML
    private ComboBox<String> filtreCategorie;
    
    @FXML
    private ComboBox<String> filtreStatut;
    
    @FXML
    private TableView<Signalement> tableSignalements;
    
    @FXML
    private TableColumn<Signalement, String> colTitre;
    
    @FXML
    private TableColumn<Signalement, String> colCategorie;
    
    @FXML
    private TableColumn<Signalement, String> colStatut;
    
    @FXML
    private TableColumn<Signalement, String> colLocalisation;
    
    @FXML
    private TableColumn<Signalement, String> colDate;
    
    @FXML
    private TextArea txtDetails;
    
    @FXML
    private Button btnRetour;
    
    @FXML
    private Label labelNombreSignalements;
    
    private ObservableList<Signalement> signalements;
    private FilteredList<Signalement> filteredSignalements;
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        // Initialiser les filtres
        filtreCategorie.getItems().addAll("Toutes", "Nids-de-poule", "Éclairage", "Déchets", 
                                         "Infrastructures", "Fuites", "Zones dangereuses");
        filtreCategorie.setValue("Toutes");
        
        filtreStatut.getItems().addAll("Tous", "Reçu", "En cours", "Résolu");
        filtreStatut.setValue("Tous");
        
        // Configurer les colonnes
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colStatut.setCellValueFactory(cellData -> 
            javafx.beans.binding.Bindings.createStringBinding(() -> 
                cellData.getValue().getStatutString()));
        colLocalisation.setCellValueFactory(new PropertyValueFactory<>("localisation"));
        colDate.setCellValueFactory(cellData -> {
            Signalement s = cellData.getValue();
            if (s.getDateCreation() != null) {
                return javafx.beans.binding.Bindings.createStringBinding(() ->
                    s.getDateCreation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                );
            }
            return javafx.beans.binding.Bindings.createStringBinding(() -> "");
        });
        
        // Charger les signalements
        chargerSignalements();
        
        // Écouter les changements de sélection
        tableSignalements.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherDetails(newVal);
            }
        });
        
        // Écouter les changements de filtres
        filtreCategorie.setOnAction(e -> appliquerFiltres());
        filtreStatut.setOnAction(e -> appliquerFiltres());
    }
    
    private void chargerSignalements() {
        SignalementService service = SignalementService.getInstance();
        int userId = DataStore.getInstance().getUtilisateurActuel().getId();
        signalements = FXCollections.observableArrayList(service.getSignalementsByUtilisateur(userId));
        filteredSignalements = new FilteredList<>(signalements);
        tableSignalements.setItems(filteredSignalements);
        appliquerFiltres();
        mettreAJourLabelNombre();
    }
    
    private void mettreAJourLabelNombre() {
        int total = signalements.size();
        int filtre = filteredSignalements.size();
        if (total == 0) {
            labelNombreSignalements.setText("Aucun signalement enregistré");
        } else if (filtre == total) {
            labelNombreSignalements.setText("Total : " + total + " signalement(s)");
        } else {
            labelNombreSignalements.setText("Affichage : " + filtre + " sur " + total + " signalement(s)");
        }
    }
    
    private void appliquerFiltres() {
        filteredSignalements.setPredicate(signalement -> {
            String categorie = filtreCategorie.getValue();
            String statut = filtreStatut.getValue();
            
            boolean matchCategorie = categorie == null || categorie.equals("Toutes") || 
                                    signalement.getCategorie().equals(categorie);
            boolean matchStatut = statut == null || statut.equals("Tous") || 
                                signalement.getStatutString().equals(statut);
            
            boolean result = matchCategorie && matchStatut;
            if (result) {
                Platform.runLater(this::mettreAJourLabelNombre);
            }
            return result;
        });
        mettreAJourLabelNombre();
    }
    
    private void afficherDetails(Signalement signalement) {
        StringBuilder sb = new StringBuilder();
        sb.append("Titre: ").append(signalement.getTitre()).append("\n\n");
        sb.append("Description:\n").append(signalement.getDescription() != null && !signalement.getDescription().isEmpty() 
            ? signalement.getDescription() : "Aucune description").append("\n\n");
        sb.append("Localisation: ").append(signalement.getLocalisation()).append("\n");
        sb.append("Catégorie: ").append(signalement.getCategorie()).append("\n");
        sb.append("Statut: ").append(signalement.getStatutString()).append("\n");
        if (signalement.getPhotoPath() != null && !signalement.getPhotoPath().isEmpty()) {
            sb.append("\nPhoto: ").append(signalement.getPhotoPath());
        }
        if (signalement.getDateCreation() != null) {
            sb.append("\n\nDate de création: ")
              .append(signalement.getDateCreation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")));
        }
        txtDetails.setText(sb.toString());
    }
    
    @FXML
    private void handleResetFiltres() {
        filtreCategorie.setValue("Toutes");
        filtreStatut.setValue("Tous");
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
}

