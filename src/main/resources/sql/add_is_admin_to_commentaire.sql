-- Ajouter la colonne is_admin à la table commentaire si elle n'existe pas déjà
SET @dbname = DATABASE();

-- Vérifier si la colonne is_admin existe déjà
SET @is_admin_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS 
                        WHERE TABLE_SCHEMA = @dbname 
                        AND TABLE_NAME = 'commentaire' 
                        AND COLUMN_NAME = 'is_admin');

-- Ajouter is_admin s'il n'existe pas
SET @sql = IF(@is_admin_exists = 0, 'ALTER TABLE commentaire ADD COLUMN is_admin BOOLEAN DEFAULT FALSE', 'SELECT "is_admin already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
