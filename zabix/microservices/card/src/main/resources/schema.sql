CREATE TABLE IF NOT EXISTS card (
    id SERIAL NOT NULL,
    frog_id INTEGER NOT NULL, -- when frog is deleted, remove all cards with it
    appuser_id INTEGER NOT NULL, -- when user is deleted, remove all their cards
    time_of_creation TIMESTAMPTZ NOT NULL,
    CONSTRAINT pk_card PRIMARY KEY (id)
);
