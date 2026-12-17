CREATE TABLE IF NOT EXISTS ember_achievements (
    account_id BIGINT UNSIGNED NOT NULL,
    badge VARCHAR(32) NOT NULL,
    unlocked_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (account_id,badge),
    FOREIGN KEY (account_id) REFERENCES ember_accounts(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
