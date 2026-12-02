INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Micro cravate', 'MIC-001', 'AUDIO', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Micro main', 'MIC-002', 'AUDIO', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Camera', 'CAM-001', 'VIDEO', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Trepied', 'TRE-001', 'VIDEO', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Videoprojecteur', 'VP-001', 'PROJECTION', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Ecran', 'ECR-001', 'INFORMATIQUE', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Hub USB', 'INF-001', 'INFORMATIQUE', TRUE);
INSERT INTO materiel (nom, numero_inventaire, categorie, actif) VALUES ('Ancien videoprojecteur', 'VP-000', 'PROJECTION', FALSE);

INSERT INTO emprunt (materiel_id, emprunteur, date_emprunt, date_retour_prevue, date_retour)
  VALUES (3, 'Paul', TRUNC(CURRENT_DATE) - 3, TRUNC(CURRENT_DATE) + 4, NULL);
INSERT INTO emprunt (materiel_id, emprunteur, date_emprunt, date_retour_prevue, date_retour)
  VALUES (5, 'Marie', TRUNC(CURRENT_DATE) - 1, TRUNC(CURRENT_DATE) + 1, NULL);
INSERT INTO emprunt (materiel_id, emprunteur, date_emprunt, date_retour_prevue, date_retour)
  VALUES (1, 'Julie', TRUNC(CURRENT_DATE) - 20, TRUNC(CURRENT_DATE) - 15, TRUNC(CURRENT_DATE) - 14);
