package model;

public enum Statut {
    RECU("Reçu"),
    EN_COURS("En cours"),
    RESOLU("Résolu");
    
    private final String libelle;
    
    Statut(String libelle) {
        this.libelle = libelle;
    }
    
    public String getLibelle() {
        return libelle;
    }
    
    public static Statut fromString(String libelle) {
        for (Statut statut : Statut.values()) {
            if (statut.libelle.equals(libelle)) {
                return statut;
            }
        }
        return RECU; // Par défaut
    }
    
    @Override
    public String toString() {
        return libelle;
    }
}

