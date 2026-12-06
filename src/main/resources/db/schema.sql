-- Schéma initial de FileTools.
CREATE TABLE IF NOT EXISTS history (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    date           TEXT    NOT NULL,
    heure          TEXT    NOT NULL,
    type_operation TEXT    NOT NULL,
    statut         TEXT    NOT NULL,
    details        TEXT
);

CREATE INDEX IF NOT EXISTS idx_history_date ON history(date DESC);
CREATE INDEX IF NOT EXISTS idx_history_type ON history(type_operation);
CREATE INDEX IF NOT EXISTS idx_history_statut ON history(statut);
