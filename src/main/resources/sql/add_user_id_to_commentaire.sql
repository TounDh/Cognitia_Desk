-- Ajouter la colonne user_id à la table commentaire si elle n'existe pas déjà
ALTER TABLE commentaire ADD COLUMN user_id INT DEFAULT NULL;

-- Ajouter une contrainte de clé étrangère vers la table user
ALTER TABLE commentaire ADD CONSTRAINT fk_commentaire_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE SET NULL;
