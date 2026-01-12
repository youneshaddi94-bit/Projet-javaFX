CREATE DATABASE IF NOT EXISTS java_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE java_db;

CREATE TABLE IF NOT EXISTS utilisateurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    role VARCHAR(20) DEFAULT 'citoyen',
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS signalements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id INT NOT NULL,
    titre VARCHAR(200) NOT NULL,
    description TEXT,
    photo_path VARCHAR(500),
    localisation VARCHAR(200),
    categorie VARCHAR(50),
    statut VARCHAR(20) DEFAULT 'Reçu',
    equipe_technique VARCHAR(100),
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
    date_modification DATETIME,
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id) ON DELETE CASCADE,
    INDEX idx_categorie (categorie),
    INDEX idx_statut (statut),
    INDEX idx_date_creation (date_creation)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO utilisateurs (nom, email, role) 
VALUES ('Administrateur', 'admin@ville.fr', 'admin')
ON DUPLICATE KEY UPDATE nom=nom;

INSERT INTO utilisateurs (nom, email, role) 
VALUES ('Jean Dupont', 'jean.dupont@email.com', 'citoyen')
ON DUPLICATE KEY UPDATE nom=nom;

INSERT INTO signalements (utilisateur_id, titre, description, localisation, categorie, statut) VALUES
(2, 'Nid-de-poule rue principale', 'Grand nid-de-poule à l\'intersection de la rue principale et de la rue des Fleurs', 'Rue Principale, 75001 Paris', 'Nids-de-poule', 'Reçu'),
(2, 'Lampadaire défectueux', 'Le lampadaire ne s\'allume plus depuis une semaine', 'Avenue de la République, 75001 Paris', 'Éclairage', 'En cours'),
(2, 'Déchets abandonnés', 'Poubelles renversées et déchets éparpillés sur le trottoir', 'Boulevard Saint-Michel, 75005 Paris', 'Déchets', 'Résolu')
ON DUPLICATE KEY UPDATE titre=titre;
