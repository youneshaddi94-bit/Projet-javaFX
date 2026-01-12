package model;

public class SignalementAvecUtilisateur {
    private Signalement signalement;
    private Utilisateur utilisateur;
    
    public SignalementAvecUtilisateur(Signalement signalement, Utilisateur utilisateur) {
        this.signalement = signalement;
        this.utilisateur = utilisateur;
    }
    
    public Signalement getSignalement() {
        return signalement;
    }
    
    public Utilisateur getUtilisateur() {
        return utilisateur;
    }
    
    // Méthodes de délégation pour faciliter l'accès
    public int getId() {
        return signalement.getId();
    }
    
    public String getTitre() {
        return signalement.getTitre();
    }
    
    public String getDescription() {
        return signalement.getDescription();
    }
    
    public String getCategorie() {
        return signalement.getCategorie();
    }
    
    public String getStatutString() {
        return signalement.getStatutString();
    }
    
    public String getLocalisation() {
        return signalement.getLocalisation();
    }
    
    public String getEquipeTechnique() {
        return signalement.getEquipeTechnique();
    }
    
    public String getNomUtilisateur() {
        return utilisateur != null ? utilisateur.getNom() : "Inconnu";
    }
    
    public String getEmailUtilisateur() {
        return utilisateur != null ? utilisateur.getEmail() : "Inconnu";
    }
    
    public java.time.LocalDateTime getDateCreation() {
        return signalement.getDateCreation();
    }
}

