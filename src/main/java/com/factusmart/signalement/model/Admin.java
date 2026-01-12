package com.factusmart.signalement.model;

public class Admin extends Utilisateur {
    private String departement;

    public Admin() {
        super();
        this.setRole("admin");
    }

    public Admin(String nom, String email, String departement) {
        super(nom, email, "admin");
        this.departement = departement;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }

    @Override
    public String toString() {
        return "Admin{" +
                "id=" + getId() +
                ", nom='" + getNom() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", departement='" + departement + '\'' +
                '}';
    }
}

