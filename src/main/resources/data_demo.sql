-- ============================================================
-- Script de données de démonstration — CinémaApp Hibernate
-- ⚠ Les tables sont créées automatiquement par Hibernate
--   (hbm2ddl.auto=update dans hibernate.cfg.xml)
--   Exécuter ce script APRÈS le premier démarrage de l'app.
-- ============================================================

USE cinema_db;

-- Spectateurs
INSERT INTO spectateurs (nom, prenom, email, telephone, date_naissance, date_inscription) VALUES
('Dupont',  'Jean',   'jean.dupont@email.com',    '0612345678', '1990-05-15', NOW()),
('Martin',  'Marie',  'marie.martin@email.com',   '0698765432', '1985-09-22', NOW()),
('Bernard', 'Paul',   'paul.bernard@email.com',   '0623456789', '2000-03-08', NOW()),
('Leclerc', 'Sophie', 'sophie.leclerc@email.com', '0687654321', '1995-11-30', NOW()),
('Moreau',  'Lucas',  'lucas.moreau@email.com',   '0634567890', '1988-07-14', NOW());

-- Films
INSERT INTO films (titre, description, duree, genre, realisateur, age_minimum) VALUES
('Avatar: La Voie de l''Eau', 'Suite des aventures sur Pandora.', 192, 'Science-Fiction', 'James Cameron', 10),
('Spider-Man: Across the Spider-Verse', 'Miles Morales traverse le multivers.', 140, 'Animation', 'Joaquim Dos Santos', 6),
('Oppenheimer', 'Le père de la bombe atomique.', 180, 'Drame', 'Christopher Nolan', 12),
('Le Petit Nicolas', 'Les aventures du célèbre écolier.', 100, 'Comédie', 'Amelle Charaf', 0),
('Mission: Impossible 7', 'Ethan Hunt face à une nouvelle menace.', 163, 'Action', 'Christopher McQuarrie', 10);

-- Séances (remplacer les film_id selon les IDs générés)
INSERT INTO seances (film_id, date_heure, salle, capacite, places_disponibles, prix, type_seance)
SELECT id, '2025-06-20 14:00:00', 'Salle 1', 150, 120, 12.50, 'D3'  FROM films WHERE titre LIKE 'Avatar%';
INSERT INTO seances (film_id, date_heure, salle, capacite, places_disponibles, prix, type_seance)
SELECT id, '2025-06-20 18:00:00', 'Salle IMAX', 200, 150, 16.00, 'IMAX' FROM films WHERE titre LIKE 'Avatar%';
INSERT INTO seances (film_id, date_heure, salle, capacite, places_disponibles, prix, type_seance)
SELECT id, '2025-06-21 15:00:00', 'Salle 2', 100, 90, 10.00, 'D2'  FROM films WHERE titre LIKE 'Spider%';
INSERT INTO seances (film_id, date_heure, salle, capacite, places_disponibles, prix, type_seance)
SELECT id, '2025-06-21 19:00:00', 'Salle 3', 120, 100, 11.00, 'D2' FROM films WHERE titre LIKE 'Oppen%';
INSERT INTO seances (film_id, date_heure, salle, capacite, places_disponibles, prix, type_seance)
SELECT id, '2025-06-22 11:00:00', 'Salle 4', 80, 70, 8.50, 'D2'   FROM films WHERE titre LIKE 'Petit%';
INSERT INTO seances (film_id, date_heure, salle, capacite, places_disponibles, prix, type_seance)
SELECT id, '2025-06-22 20:00:00', 'Salle 1', 150, 110, 13.00, 'D2' FROM films WHERE titre LIKE 'Mission%';
