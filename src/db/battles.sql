CREATE TABLE IF NOT EXISTS ember_battles (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    account_id BIGINT UNSIGNED NOT NULL,
    run_seed BIGINT NOT NULL,
    battle_no INT UNSIGNED NOT NULL,
    won BOOLEAN NOT NULL,
    foe VARCHAR(32) NOT NULL,
    rounds INT UNSIGNED NOT NULL,
    hp INT UNSIGNED NOT NULL,
    max_hp INT UNSIGNED NOT NULL,
    finished_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    UNIQUE KEY one_outcome (account_id,run_seed,battle_no,won),
    INDEX recent (account_id,id),
    FOREIGN KEY (account_id,run_seed) REFERENCES ember_runs(account_id,run_seed) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
