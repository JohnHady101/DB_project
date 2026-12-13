-- Version 1: core Lost and Found schema.
-- IF NOT EXISTS keeps the migration safe when Hibernate already created the
-- tables with hbm2ddl.auto=update.

CREATE TABLE IF NOT EXISTS users (
    user_id      SERIAL PRIMARY KEY,
    first_name   VARCHAR(50)  NOT NULL,
    middle_name  VARCHAR(50),
    last_name    VARCHAR(50)  NOT NULL,
    email        VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(20)  NOT NULL UNIQUE,
    gender       VARCHAR(20),
    birth_date   DATE,
    city         VARCHAR(100),
    street       VARCHAR(150),
    postal_code  VARCHAR(20)  NOT NULL UNIQUE
);

CREATE OR REPLACE VIEW user_age AS
SELECT user_id,
       DATE_PART('year', AGE(CURRENT_DATE, birth_date))::INT AS age
FROM users;

CREATE TABLE IF NOT EXISTS location (
    location_id SERIAL PRIMARY KEY,
    city        VARCHAR(100),
    street      VARCHAR(150),
    landmark    VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS item (
    item_id           SERIAL PRIMARY KEY,
    type              VARCHAR(50) NOT NULL,
    color             VARCHAR(30)[],
    status            VARCHAR(20) NOT NULL DEFAULT 'open'
                      CHECK (status IN ('open', 'found', 'claimed', 'returned')),
    lost_date         DATE,
    found_date        DATE,
    lost_location_id  INT NOT NULL REFERENCES location(location_id),
    found_location_id INT NOT NULL REFERENCES location(location_id),
    CHECK (lost_date IS NULL OR found_date IS NULL OR lost_date <= found_date)
);

CREATE TABLE IF NOT EXISTS report (
    user_id     INT NOT NULL REFERENCES users(user_id),
    item_id     INT NOT NULL REFERENCES item(item_id),
    report_type VARCHAR(10) NOT NULL CHECK (report_type IN ('lost', 'found')),
    report_date DATE NOT NULL DEFAULT CURRENT_DATE,
    PRIMARY KEY (user_id, item_id, report_type)
);

CREATE TABLE IF NOT EXISTS claim (
    claim_id             SERIAL PRIMARY KEY,
    user_id              INT NOT NULL REFERENCES users(user_id),
    item_id              INT REFERENCES item(item_id),
    delivery_location_id INT NOT NULL REFERENCES location(location_id),
    claim_date           DATE NOT NULL DEFAULT CURRENT_DATE,
    status               VARCHAR(20) NOT NULL DEFAULT 'pending'
                         CHECK (status IN ('pending', 'approved', 'rejected')),
    proof                TEXT
);
