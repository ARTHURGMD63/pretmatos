-- ===== Matériels (id 1 à 8) =====
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Micro cravate', 'MIC-001', 'AUDIO', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Micro main', 'MIC-002', 'AUDIO', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Camera', 'CAM-001', 'VIDEO', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Trepied', 'TRE-001', 'VIDEO', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Videoprojecteur', 'VP-001', 'PROJECTION', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Ecran', 'ECR-001', 'INFORMATIQUE', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Hub USB', 'INF-001', 'INFORMATIQUE', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Ancien videoprojecteur', 'VP-000', 'PROJECTION', FALSE);

-- ===== Emprunts (id 1 à 3), dates relatives au jour du lancement =====

INSERT INTO emprunt (materiel_id, emprunteur, date_emprunt, date_retour_prevue, date_retour)
  VALUES (3, 'Paul', DATEADD('DAY', -3, CURRENT_DATE), DATEADD('DAY', 4, CURRENT_DATE), NULL);

INSERT INTO emprunt (materiel_id, emprunteur, date_emprunt, date_retour_prevue, date_retour)
  VALUES (5, 'Marie', DATEADD('DAY', -1, CURRENT_DATE), DATEADD('DAY', 1, CURRENT_DATE), NULL);

INSERT INTO emprunt (materiel_id, emprunteur, date_emprunt, date_retour_prevue, date_retour)
  VALUES (1, 'Julie', DATEADD('DAY', -20, CURRENT_DATE), DATEADD('DAY', -15, CURRENT_DATE), DATEADD('DAY', -14, CURRENT_DATE));