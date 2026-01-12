package model;

import java.time.LocalDateTime;

public class Signalement {
    private int id;
    private int utilisateurId;
    private String titre;
    private String description;
    private String photoPath;
    private String localisation;
    private String categorie;
    private Statut statut;
    private String equipeTechnique;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;

    public Signalement() {
        this.dateCreation = LocalDateTime.now();
        this.statut = Statut.RECU;
    }

    public Signalement(int utilisateurId, String titre, String description, String photoPath, 
                      String localisation, String categorie) {
        this();
        this.utilisateurId = utilisateurId;
        this.titre = titre;
        this.description = description;
        this.photoPath = photoPath;
        this.localisation = localisation;
        this.categorie = categorie;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(int utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getLocalisation() {
        return localisation;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
        this.dateModification = LocalDateTime.now();
    }
    
    public String getStatutString() {
        return statut != null ? statut.getLibelle() : Statut.RECU.getLibelle();
    }
    
    public void setStatutString(String statutString) {
        this.statut = Statut.fromString(statutString);
    }

    public String getEquipeTechnique() {
        return equipeTechnique;
    }

    public void setEquipeTechnique(String equipeTechnique) {
        this.equipeTechnique = equipeTechnique;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }

    @Override
    public String toString() {
        return "Signalement{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", categorie='" + categorie + '\'' +
                ", statut='" + statut + '\'' +
                '}';
    }
}

