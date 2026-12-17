CREATE TABLE IF NOT EXISTS ember_accounts (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT COLLATE BINARY NOT NULL UNIQUE,
    password_salt BLOB NOT NULL,
    password_hash BLOB NOT NULL,
    phone_hash BLOB,
    iterations INTEGER NOT NULL,
    enabled INTEGER NOT NULL DEFAULT 1,
    created_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%d %H:%M:%f','now','localtime'))
);
CREATE TABLE IF NOT EXISTS ember_saves (
    account_id INTEGER NOT NULL REFERENCES ember_accounts(id) ON DELETE CASCADE,
    slot INTEGER NOT NULL,
    revision INTEGER NOT NULL,
    job TEXT NOT NULL,
    chapter INTEGER NOT NULL,
    floor_no INTEGER NOT NULL,
    wins INTEGER NOT NULL,
    payload BLOB NOT NULL,
    updated_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%d %H:%M:%f','now','localtime')),
    PRIMARY KEY (account_id,slot)
);
CREATE TABLE IF NOT EXISTS ember_runs (
    account_id INTEGER NOT NULL REFERENCES ember_accounts(id) ON DELETE CASCADE,
    run_seed INTEGER NOT NULL,
    job TEXT NOT NULL,
    best_wins INTEGER NOT NULL,
    PRIMARY KEY (account_id,run_seed)
);
CREATE TABLE IF NOT EXISTS ember_battles (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    account_id INTEGER NOT NULL,
    run_seed INTEGER NOT NULL,
    battle_no INTEGER NOT NULL,
    won INTEGER NOT NULL,
    foe TEXT NOT NULL,
    rounds INTEGER NOT NULL,
    hp INTEGER NOT NULL,
    max_hp INTEGER NOT NULL,
    finished_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%d %H:%M:%f','now','localtime')),
    UNIQUE (account_id,run_seed,battle_no,won),
    FOREIGN KEY (account_id,run_seed) REFERENCES ember_runs(account_id,run_seed) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS recent_battles ON ember_battles(account_id,id);
CREATE TABLE IF NOT EXISTS ember_achievements (
    account_id INTEGER NOT NULL REFERENCES ember_accounts(id) ON DELETE CASCADE,
    badge TEXT NOT NULL,
    unlocked_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%d %H:%M:%f','now','localtime')),
    PRIMARY KEY (account_id,badge)
);
CREATE TABLE IF NOT EXISTS ember_collection (
    account_id INTEGER NOT NULL REFERENCES ember_accounts(id) ON DELETE CASCADE,
    entry_key TEXT NOT NULL,
    best_level INTEGER NOT NULL,
    PRIMARY KEY (account_id,entry_key)
);
