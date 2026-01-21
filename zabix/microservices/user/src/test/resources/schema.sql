CREATE TABLE IF NOT EXISTS appuser (
    id SERIAL NOT NULL,
    name VARCHAR(32) NOT NULL,
    email VARCHAR(128) NOT NULL,
    last_card_generation_time TIMESTAMPTZ,
    last_vote_time TIMESTAMPTZ,
    user_role VARCHAR(24) NOT NULL,
    CONSTRAINT pk_appuser PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS credentials (
    user_id INTEGER NOT NULL,
    hashed_password TEXT NOT NULL,
    CONSTRAINT pk_credentials PRIMARY KEY (user_id),
    CONSTRAINT fk_credentials_appuser_id FOREIGN KEY(user_id) REFERENCES appuser (id)
);
