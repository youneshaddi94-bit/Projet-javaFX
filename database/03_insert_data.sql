/* Utiliser la base de données java_db */
USE java_db;

/* Insérer un utilisateur admin par défaut */
INSERT INTO utilisateurs (nom, email, role) 
VALUES ('Administrateur', 'admin@ville.fr', 'admin')
ON DUPLICATE KEY UPDATE nom=nom;

/* Insérer un utilisateur citoyen de démonstration */
INSERT INTO utilisateurs (nom, email, role) 
VALUES ('Jean Dupont', 'jean.dupont@email.com', 'citoyen')
ON DUPLICATE KEY UPDATE nom=nom;

/* Insérer quelques signalements de démonstration (optionnel) */
INSERT INTO signalements (utilisateur_id, titre, description, localisation, categorie, statut) VALUES
(2, 'Nid-de-poule rue principale', 'Grand nid-de-poule à l\'intersection de la rue principale et de la rue des Fleurs', 'Rue Principale, 75001 Paris', 'Nids-de-poule', 'Reçu'),
(2, 'Lampadaire défectueux', 'Le lampadaire ne s\'allume plus depuis une semaine', 'Avenue de la République, 75001 Paris', 'Éclairage', 'En cours'),
(2, 'Déchets abandonnés', 'Poubelles renversées et déchets éparpillés sur le trottoir', 'Boulevard Saint-Michel, 75005 Paris', 'Déchets', 'Résolu')
ON DUPLICATE KEY UPDATE titre=titre;

