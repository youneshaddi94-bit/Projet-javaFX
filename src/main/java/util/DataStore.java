package util;

import model.Utilisateur;
import service.SignalementService;

public class DataStore {
    private static DataStore instance;
    private Utilisateur utilisateurActuel;
    
    private DataStore() {
    }
    
    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }
    
    public void loadDefaultUsers() {
        // Cette méthode n'est plus utilisée car on utilise maintenant le login
        // Les utilisateurs sont créés via la page de login
    }
    
    public Utilisateur getUtilisateurActuel() {
        return utilisateurActuel;
    }
    
    public void setUtilisateurActuel(Utilisateur utilisateur) {
        this.utilisateurActuel = utilisateur;
    }
}

