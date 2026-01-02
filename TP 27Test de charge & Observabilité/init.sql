-- Initialisation de la base de données pour le TP de charge et observabilité

-- Création de la base si elle n'existe pas
CREATE DATABASE IF NOT EXISTS bookdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Utilisation de la base de données
USE bookdb;

-- Création de la table books
CREATE TABLE IF NOT EXISTS books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_stock (stock)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertion de données de test initiales (optionnel)
-- Ces données peuvent être utilisées pour les premiers tests
INSERT IGNORE INTO books (id, title, author, stock) VALUES 
(1, 'Livre Test 1', 'Auteur Test', 10),
(2, 'Livre Test 2', 'Auteur Test', 5),
(3, 'Livre Test 3', 'Auteur Test', 15);

-- Affichage des données initiales
SELECT 'Base de données initialisée avec succès' as message;
SELECT COUNT(*) as nombre_de_livres FROM books;
