CREATE TABLE IF NOT EXISTS ember_collection (
    account_id BIGINT UNSIGNED NOT NULL,
    entry_key VARCHAR(32) NOT NULL,
    best_level TINYINT NOT NULL,
    PRIMARY KEY (account_id,entry_key),
    FOREIGN KEY (account_id) REFERENCES ember_accounts(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
