-- Script de création de la table pour phpMyAdmin (XAMPP)
-- Sélectionnez la base de données 'stockdb' avant d'exécuter ce script

CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    reference VARCHAR(50) UNIQUE NOT NULL,
    description TEXT,
    quantity INT NOT NULL DEFAULT 0,
    price DECIMAL(10, 2) NOT NULL,
    location VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Exemple de données initiales (optionnel)
INSERT INTO products (name, reference, description, quantity, price, location) VALUES 
('Ordinateur Portable', 'LAP-001', 'PC Portable 15 pouces', 10, 850.00, 'Rayon A1'),
('Souris Sans Fil', 'MOU-002', 'Souris optique ergonomique', 50, 25.50, 'Rayon B2');
