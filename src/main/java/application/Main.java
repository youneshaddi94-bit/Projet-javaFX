package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.SignalementService;

public class Main extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialiser les services
            SignalementService.getInstance().initializeDatabase();
            
            // Charger la page de login
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root, 600, 700);
            
            primaryStage.setTitle("Connexion - Plateforme de Signalement Urbain");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
            primaryStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de l'application: " + e.getMessage());
        }
    }
    
    @Override
    public void stop() {
        SignalementService.getInstance().closeConnection();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
