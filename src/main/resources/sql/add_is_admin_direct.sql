-- Ajouter directement la colonne is_admin à la table commentaire s'il n'existe pas déjà
ALTER TABLE commentaire ADD COLUMN is_admin BOOLEAN DEFAULT FALSE;

-- En cas d'erreur (si la colonne existe déjà), cette requête sera ignorée
