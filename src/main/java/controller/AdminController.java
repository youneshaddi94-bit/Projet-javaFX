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
import javafx.stage.Stage;
import model.Signalement;
import model.SignalementAvecUtilisateur;
import model.Utilisateur;
import service.SignalementService;
import util.DataStore;

public class AdminController implements Initializable {
    
    @FXML
    private ComboBox<String> filtreCategorie;
    
    @FXML
    private ComboBox<String> filtreStatut;
    
    @FXML
    private TextField txtRecherche;
    
    @FXML
    private TableView<SignalementAvecUtilisateur> tableSignalements;
    
    @FXML
    private TableColumn<SignalementAvecUtilisateur, Integer> colId;
    
    @FXML
    private TableColumn<SignalementAvecUtilisateur, String> colCitoyen;
    
    @FXML
    private TableColumn<SignalementAvecUtilisateur, String> colTitre;
    
    @FXML
    private TableColumn<SignalementAvecUtilisateur, String> colDescription;
    
    @FXML
    private TableColumn<SignalementAvecUtilisateur, String> colCategorie;
    
    @FXML
    private TableColumn<SignalementAvecUtilisateur, String> colStatut;
    
    @FXML
    private TableColumn<SignalementAvecUtilisateur, String> colLocalisation;
    
    @FXML
    private TableColumn<SignalementAvecUtilisateur, String> colEquipe;
    
    @FXML
    private TableColumn<SignalementAvecUtilisateur, String> colDate;
    
    @FXML
    private ComboBox<String> comboStatut;
    
    @FXML
    private TextField txtEquipe;
    
    @FXML
    private Button btnRetour;
    
    @FXML
    private Button btnSauvegarder;
    
    @FXML
    private Button btnSupprimer;
    
    @FXML
    private Button btnValider;
    
    @FXML
    private Button btnRafraichir;
    
    @FXML
    private Label labelTotal;
    
    @FXML
    private Label labelRecu;
    
    @FXML
    private Label labelEnCours;
    
    @FXML
    private Label labelResolu;
    
    private ObservableList<SignalementAvecUtilisateur> signalements;
    private FilteredList<SignalementAvecUtilisateur> filteredSignalements;
    private SignalementAvecUtilisateur signalementSelectionne;
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        // Vérifier que l'utilisateur est admin
        Utilisateur user = DataStore.getInstance().getUtilisateurActuel();
        if (user == null || !user.isAdmin()) {
            showAlert("Accès refusé", "Vous devez être administrateur pour accéder à cette page.", Alert.AlertType.WARNING);
            handleRetour();
            return;
        }
        
        // Initialiser les filtres
        filtreCategorie.getItems().addAll("Toutes", "Nids-de-poule", "Éclairage", "Déchets", 
                                         "Infrastructures", "Fuites", "Zones dangereuses");
        filtreCategorie.setValue("Toutes");
        
        filtreStatut.getItems().addAll("Tous", "Reçu", "En cours", "Résolu");
        filtreStatut.setValue("Tous");
        
        // Initialiser le combo statut
        comboStatut.getItems().addAll("Reçu", "En cours", "Résolu");
        
        // Configurer les colonnes
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        // Colonne Citoyen avec nom et email
        colCitoyen.setCellValueFactory(cellData -> 
            javafx.beans.binding.Bindings.createStringBinding(() -> {
                SignalementAvecUtilisateur sau = cellData.getValue();
                String nom = sau.getNomUtilisateur();
                String email = sau.getEmailUtilisateur();
                return nom + "\n" + email;
            }));
        
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colStatut.setCellValueFactory(cellData -> 
            javafx.beans.binding.Bindings.createStringBinding(() -> 
                cellData.getValue().getStatutString()));
        colLocalisation.setCellValueFactory(new PropertyValueFactory<>("localisation"));
        
        // Charger les signalements
        chargerSignalements();
        
        // Écouter les changements de sélection
        tableSignalements.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            signalementSelectionne = newVal;
            if (newVal != null) {
                Signalement s = newVal.getSignalement();
                comboStatut.setValue(s.getStatutString());
                txtEquipe.setText(s.getEquipeTechnique() != null ? s.getEquipeTechnique() : "");
            }
        });
        
        // Écouter les changements de filtres
        filtreCategorie.setOnAction(e -> appliquerFiltres());
        filtreStatut.setOnAction(e -> appliquerFiltres());
        
        // Écouter les changements de recherche
        txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> appliquerFiltres());
    }
    
    private void chargerSignalements() {
        SignalementService service = SignalementService.getInstance();
        java.util.List<SignalementAvecUtilisateur> tousSignalements = service.getAllSignalementsAvecUtilisateur();
        signalements = FXCollections.observableArrayList(tousSignalements);
        filteredSignalements = new FilteredList<>(signalements);
        tableSignalements.setItems(filteredSignalements);
        appliquerFiltres();
        mettreAJourStatistiques();
        
        // Afficher un message si aucun signalement
        if (tousSignalements.isEmpty()) {
            System.out.println("Aucun signalement de citoyen trouvé dans la base de données.");
        } else {
            System.out.println("Nombre de signalements chargés: " + tousSignalements.size());
        }
    }
    
    private void mettreAJourStatistiques() {
        int total = signalements.size();
        int recu = 0, enCours = 0, resolu = 0;
        
        for (SignalementAvecUtilisateur sau : signalements) {
            String statut = sau.getStatutString();
            if ("Reçu".equals(statut)) recu++;
            else if ("En cours".equals(statut)) enCours++;
            else if ("Résolu".equals(statut)) resolu++;
        }
        
        labelTotal.setText(String.valueOf(total));
        labelRecu.setText(String.valueOf(recu));
        labelEnCours.setText(String.valueOf(enCours));
        labelResolu.setText(String.valueOf(resolu));
    }
    
    private void appliquerFiltres() {
        filteredSignalements.setPredicate(sau -> {
            String categorie = filtreCategorie.getValue();
            String statut = filtreStatut.getValue();
            String recherche = txtRecherche.getText().toLowerCase();
            
            boolean matchCategorie = categorie == null || categorie.equals("Toutes") || 
                                    sau.getCategorie().equals(categorie);
            boolean matchStatut = statut == null || statut.equals("Tous") || 
                                sau.getStatutString().equals(statut);
            boolean matchRecherche = recherche.isEmpty() || 
                                    (sau.getTitre() != null && sau.getTitre().toLowerCase().contains(recherche)) ||
                                    (sau.getLocalisation() != null && sau.getLocalisation().toLowerCase().contains(recherche)) ||
                                    (sau.getDescription() != null && sau.getDescription().toLowerCase().contains(recherche)) ||
                                    (sau.getNomUtilisateur() != null && sau.getNomUtilisateur().toLowerCase().contains(recherche)) ||
                                    (sau.getEmailUtilisateur() != null && sau.getEmailUtilisateur().toLowerCase().contains(recherche));
            
            return matchCategorie && matchStatut && matchRecherche;
        });
    }
    
    @FXML
    private void handleResetFiltres() {
        filtreCategorie.setValue("Toutes");
        filtreStatut.setValue("Tous");
        txtRecherche.clear();
    }
    
    @FXML
    private void handleRafraichir() {
        chargerSignalements();
        showAlert("Information", "Liste des signalements rafraîchie", Alert.AlertType.INFORMATION);
    }
    
    @FXML
    private void handleSauvegarder() {
        if (signalementSelectionne == null) {
            showAlert("Erreur", "Veuillez sélectionner un signalement", Alert.AlertType.WARNING);
            return;
        }
        
        if (comboStatut.getValue() == null) {
            showAlert("Erreur", "Veuillez sélectionner un statut", Alert.AlertType.WARNING);
            return;
        }
        
        // Confirmation
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmation");
        confirmAlert.setHeaderText("Modifier le signalement");
        confirmAlert.setContentText("Êtes-vous sûr de vouloir modifier ce signalement ?");
        
        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Signalement s = signalementSelectionne.getSignalement();
            s.setStatutString(comboStatut.getValue());
            s.setEquipeTechnique(txtEquipe.getText().trim());
            
            SignalementService service = SignalementService.getInstance();
            service.updateSignalement(s);
            
            showAlert("Succès", "✅ Signalement mis à jour avec succès !", Alert.AlertType.INFORMATION);
            chargerSignalements(); // Rafraîchir la liste
        }
    }
    
    @FXML
    private void handleValider() {
        if (signalementSelectionne == null) {
            showAlert("Erreur", "Veuillez sélectionner un signalement à valider", Alert.AlertType.WARNING);
            return;
        }
        
        Signalement s = signalementSelectionne.getSignalement();
        String statutActuel = s.getStatutString();
        
        // Déterminer le nouveau statut
        String nouveauStatut;
        if ("Reçu".equals(statutActuel)) {
            nouveauStatut = "En cours";
        } else if ("En cours".equals(statutActuel)) {
            nouveauStatut = "Résolu";
        } else {
            showAlert("Information", "Ce signalement est déjà résolu", Alert.AlertType.INFORMATION);
            return;
        }
        
        // Confirmation
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Validation");
        confirmAlert.setHeaderText("Valider le signalement #" + s.getId());
        confirmAlert.setContentText("Voulez-vous passer ce signalement au statut '" + nouveauStatut + "' ?");
        
        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            s.setStatutString(nouveauStatut);
            
            SignalementService service = SignalementService.getInstance();
            service.updateSignalement(s);
            
            showAlert("Succès", "✅ Signalement validé ! Statut: " + nouveauStatut, Alert.AlertType.INFORMATION);
            chargerSignalements(); // Rafraîchir la liste
        }
    }
    
    @FXML
    private void handleSupprimer() {
        if (signalementSelectionne == null) {
            showAlert("Erreur", "Veuillez sélectionner un signalement à supprimer", Alert.AlertType.WARNING);
            return;
        }
        
        Signalement s = signalementSelectionne.getSignalement();
        
        // Confirmation de suppression
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmation de suppression");
        confirmAlert.setHeaderText("Supprimer le signalement #" + s.getId());
        confirmAlert.setContentText("Signalement de: " + signalementSelectionne.getNomUtilisateur() + 
                                    "\nTitre: " + s.getTitre() +
                                    "\n\nÊtes-vous sûr de vouloir supprimer ce signalement ?\nCette action est irréversible.");
        
        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            SignalementService service = SignalementService.getInstance();
            service.deleteSignalement(s.getId());
            
            showAlert("Succès", "✅ Signalement supprimé avec succès", Alert.AlertType.INFORMATION);
            signalementSelectionne = null;
            comboStatut.setValue(null);
            txtEquipe.clear();
            chargerSignalements(); // Rafraîchir la liste
        }
    }
    
    @FXML
    private void handleRetour() {
        // Pour les admins, le bouton retour redirige vers la déconnexion
        // car ils ne doivent pas accéder à la page d'accueil citoyen
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Déconnexion");
        confirmAlert.setHeaderText("Voulez-vous vous déconnecter ?");
        confirmAlert.setContentText("Vous serez redirigé vers la page de connexion.");
        
        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            DataStore.getInstance().setUtilisateurActuel(null);
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) btnRetour.getScene().getWindow();
                stage.setScene(new Scene(root, 600, 700));
                stage.setTitle("Connexion - Plateforme de Signalement Urbain");
            } catch (Exception e) {
                e.printStackTrace();
            }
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

