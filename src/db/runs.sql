CREATE TABLE IF NOT EXISTS ember_runs (
    account_id BIGINT UNSIGNED NOT NULL,
    run_seed BIGINT NOT NULL,
    job VARCHAR(16) NOT NULL,
    best_wins INT UNSIGNED NOT NULL,
    PRIMARY KEY (account_id,run_seed),
    FOREIGN KEY (account_id) REFERENCES ember_accounts(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
