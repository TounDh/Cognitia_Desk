-- Script à exécuter manuellement dans votre système de gestion de base de données
-- Ajouter la colonne is_admin à la table commentaire
ALTER TABLE commentaire ADD COLUMN is_admin BOOLEAN DEFAULT FALSE;

-- Vérifier que la colonne a été ajoutée
SELECT COLUMN_NAME, DATA_TYPE 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_NAME = 'commentaire' AND COLUMN_NAME = 'is_admin';
