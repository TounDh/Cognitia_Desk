-- Ajouter les champs pour le verrouillage de compte s'ils n'existent pas déjà
SET @dbname = DATABASE();

-- Vérifier si la colonne login_attempts existe déjà
SET @login_attempts_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
                            WHERE TABLE_SCHEMA = @dbname
                            AND TABLE_NAME = 'user'
                            AND COLUMN_NAME = 'login_attempts');

-- Vérifier si la colonne is_locked existe déjà
SET @is_locked_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
                        WHERE TABLE_SCHEMA = @dbname
                        AND TABLE_NAME = 'user'
                        AND COLUMN_NAME = 'is_locked');

-- Vérifier si la colonne locked_until existe déjà
SET @locked_until_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
                           WHERE TABLE_SCHEMA = @dbname
                           AND TABLE_NAME = 'user'
                           AND COLUMN_NAME = 'locked_until');

-- Ajouter login_attempts s'il n'existe pas
SET @sql = IF(@login_attempts_exists = 0, 'ALTER TABLE user ADD COLUMN login_attempts INT DEFAULT 0', 'SELECT "login_attempts already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Ajouter is_locked s'il n'existe pas
SET @sql = IF(@is_locked_exists = 0, 'ALTER TABLE user ADD COLUMN is_locked BOOLEAN DEFAULT FALSE', 'SELECT "is_locked already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Ajouter locked_until s'il n'existe pas
SET @sql = IF(@locked_until_exists = 0, 'ALTER TABLE user ADD COLUMN locked_until DATETIME DEFAULT NULL', 'SELECT "locked_until already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Créer la table user_log si elle n'existe pas déjà
CREATE TABLE IF NOT EXISTS user_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    action VARCHAR(50) NOT NULL,
    created_at DATETIME NOT NULL,
    details TEXT,
    modified_fields JSON,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
);

-- Vérifier si les index existent déjà
SET @idx_user_log_user_id_exists = (SELECT COUNT(*) FROM information_schema.STATISTICS
                                  WHERE TABLE_SCHEMA = @dbname
                                  AND TABLE_NAME = 'user_log'
                                  AND INDEX_NAME = 'idx_user_log_user_id');

SET @idx_user_log_action_exists = (SELECT COUNT(*) FROM information_schema.STATISTICS
                                 WHERE TABLE_SCHEMA = @dbname
                                 AND TABLE_NAME = 'user_log'
                                 AND INDEX_NAME = 'idx_user_log_action');

SET @idx_user_log_created_at_exists = (SELECT COUNT(*) FROM information_schema.STATISTICS
                                     WHERE TABLE_SCHEMA = @dbname
                                     AND TABLE_NAME = 'user_log'
                                     AND INDEX_NAME = 'idx_user_log_created_at');

-- Ajouter les index s'ils n'existent pas
SET @sql = IF(@idx_user_log_user_id_exists = 0, 'CREATE INDEX idx_user_log_user_id ON user_log(user_id)', 'SELECT "idx_user_log_user_id already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(@idx_user_log_action_exists = 0, 'CREATE INDEX idx_user_log_action ON user_log(action)', 'SELECT "idx_user_log_action already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(@idx_user_log_created_at_exists = 0, 'CREATE INDEX idx_user_log_created_at ON user_log(created_at)', 'SELECT "idx_user_log_created_at already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
