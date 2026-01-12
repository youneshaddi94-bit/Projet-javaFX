package com.factusmart.signalement.database;

import com.factusmart.signalement.model.Signalement;
import com.factusmart.signalement.model.Utilisateur;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/java_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private Connection connection;

    public DatabaseManager() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver MySQL non trouvé: " + e.getMessage());
        }
    }

    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la fermeture de la connexion: " + e.getMessage());
        }
    }

    // Initialisation de la base de données
    public void initializeDatabase() {
        try (Connection conn = getConnection()) {
            // Créer la table utilisateurs
            String createUtilisateurs = "CREATE TABLE IF NOT EXISTS utilisateurs (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "nom VARCHAR(100) NOT NULL, " +
                    "email VARCHAR(100) UNIQUE NOT NULL, " +
                    "role VARCHAR(20) DEFAULT 'citoyen'" +
                    ")";
            
            // Créer la table signalements
            String createSignalements = "CREATE TABLE IF NOT EXISTS signalements (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "utilisateur_id INT NOT NULL, " +
                    "titre VARCHAR(200) NOT NULL, " +
                    "description TEXT, " +
                    "photo_path VARCHAR(500), " +
                    "localisation VARCHAR(200), " +
                    "categorie VARCHAR(50), " +
                    "statut VARCHAR(20) DEFAULT 'Reçu', " +
                    "equipe_technique VARCHAR(100), " +
                    "date_creation DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                    "date_modification DATETIME, " +
                    "FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id) ON DELETE CASCADE" +
                    ")";

            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createUtilisateurs);
                stmt.execute(createSignalements);
                System.out.println("Base de données initialisée avec succès");
            }

            // Créer un utilisateur admin par défaut si inexistant
            createDefaultAdmin(conn);

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'initialisation de la base de données: " + e.getMessage());
        }
    }

    private void createDefaultAdmin(Connection conn) {
        try {
            String checkAdmin = "SELECT COUNT(*) FROM utilisateurs WHERE role = 'admin'";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(checkAdmin)) {
                if (rs.next() && rs.getInt(1) == 0) {
                    String insertAdmin = "INSERT INTO utilisateurs (nom, email, role) VALUES (?, ?, ?)";
                    try (PreparedStatement pstmt = conn.prepareStatement(insertAdmin)) {
                        pstmt.setString(1, "Administrateur");
                        pstmt.setString(2, "admin@ville.fr");
                        pstmt.setString(3, "admin");
                        pstmt.executeUpdate();
                        System.out.println("Administrateur par défaut créé");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création de l'admin: " + e.getMessage());
        }
    }

    // Méthodes pour les utilisateurs
    public int createUtilisateur(Utilisateur utilisateur) {
        String sql = "INSERT INTO utilisateurs (nom, email, role) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, utilisateur.getNom());
            pstmt.setString(2, utilisateur.getEmail());
            pstmt.setString(3, utilisateur.getRole());
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création de l'utilisateur: " + e.getMessage());
        }
        return -1;
    }

    public Utilisateur getUtilisateurById(int id) {
        String sql = "SELECT * FROM utilisateurs WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Utilisateur(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("email"),
                            rs.getString("role")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de l'utilisateur: " + e.getMessage());
        }
        return null;
    }

    // Méthodes pour les signalements
    public int createSignalement(Signalement signalement) {
        String sql = "INSERT INTO signalements (utilisateur_id, titre, description, photo_path, " +
                    "localisation, categorie, statut, date_creation) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, signalement.getUtilisateurId());
            pstmt.setString(2, signalement.getTitre());
            pstmt.setString(3, signalement.getDescription());
            pstmt.setString(4, signalement.getPhotoPath());
            pstmt.setString(5, signalement.getLocalisation());
            pstmt.setString(6, signalement.getCategorie());
            pstmt.setString(7, signalement.getStatut());
            pstmt.setTimestamp(8, Timestamp.valueOf(signalement.getDateCreation()));
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création du signalement: " + e.getMessage());
        }
        return -1;
    }

    public List<Signalement> getAllSignalements() {
        List<Signalement> signalements = new ArrayList<>();
        String sql = "SELECT * FROM signalements ORDER BY date_creation DESC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                signalements.add(mapResultSetToSignalement(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des signalements: " + e.getMessage());
        }
        return signalements;
    }

    public List<Signalement> getSignalementsByUtilisateur(int utilisateurId) {
        List<Signalement> signalements = new ArrayList<>();
        String sql = "SELECT * FROM signalements WHERE utilisateur_id = ? ORDER BY date_creation DESC";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, utilisateurId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    signalements.add(mapResultSetToSignalement(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des signalements: " + e.getMessage());
        }
        return signalements;
    }

    public void updateSignalement(Signalement signalement) {
        String sql = "UPDATE signalements SET titre = ?, description = ?, photo_path = ?, " +
                    "localisation = ?, categorie = ?, statut = ?, equipe_technique = ?, " +
                    "date_modification = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, signalement.getTitre());
            pstmt.setString(2, signalement.getDescription());
            pstmt.setString(3, signalement.getPhotoPath());
            pstmt.setString(4, signalement.getLocalisation());
            pstmt.setString(5, signalement.getCategorie());
            pstmt.setString(6, signalement.getStatut());
            pstmt.setString(7, signalement.getEquipeTechnique());
            if (signalement.getDateModification() != null) {
                pstmt.setTimestamp(8, Timestamp.valueOf(signalement.getDateModification()));
            } else {
                pstmt.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
            }
            pstmt.setInt(9, signalement.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour du signalement: " + e.getMessage());
        }
    }

    public void deleteSignalement(int id) {
        String sql = "DELETE FROM signalements WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression du signalement: " + e.getMessage());
        }
    }

    private Signalement mapResultSetToSignalement(ResultSet rs) throws SQLException {
        Signalement signalement = new Signalement();
        signalement.setId(rs.getInt("id"));
        signalement.setUtilisateurId(rs.getInt("utilisateur_id"));
        signalement.setTitre(rs.getString("titre"));
        signalement.setDescription(rs.getString("description"));
        signalement.setPhotoPath(rs.getString("photo_path"));
        signalement.setLocalisation(rs.getString("localisation"));
        signalement.setCategorie(rs.getString("categorie"));
        signalement.setStatut(rs.getString("statut"));
        signalement.setEquipeTechnique(rs.getString("equipe_technique"));
        
        Timestamp dateCreation = rs.getTimestamp("date_creation");
        if (dateCreation != null) {
            signalement.setDateCreation(dateCreation.toLocalDateTime());
        }
        
        Timestamp dateModification = rs.getTimestamp("date_modification");
        if (dateModification != null) {
            signalement.setDateModification(dateModification.toLocalDateTime());
        }
        
        return signalement;
    }
}

