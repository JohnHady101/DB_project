-- Lost and Found database - complete PostgreSQL schema and Phase 2 objects.
-- The script is idempotent so it can also be run against a database that
-- Hibernate has already created with hbm2ddl.auto=update.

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
    color             VARCHAR(30)[],   -- multivalued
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

-- ---------------------------------------------------------------------------
-- Phase 2: views, materialized view, stored logic and indexes
-- ---------------------------------------------------------------------------

-- A view that simplifies a multi-table join for claim lookups.
CREATE OR REPLACE VIEW claim_details AS
SELECT c.claim_id,
       c.claim_date,
       c.status AS claim_status,
       c.proof,
       u.user_id,
       CONCAT_WS(' ', u.first_name, u.middle_name, u.last_name) AS claimant_name,
       u.email,
       i.item_id,
       i.type AS item_type,
       i.status AS item_status,
       dl.location_id AS delivery_location_id,
       dl.city AS delivery_city,
       dl.street AS delivery_street,
       dl.landmark AS delivery_landmark
FROM claim c
JOIN users u ON u.user_id = c.user_id
JOIN location dl ON dl.location_id = c.delivery_location_id
LEFT JOIN item i ON i.item_id = c.item_id;

-- Aggregated reporting data, refreshed after data changes.
CREATE MATERIALIZED VIEW IF NOT EXISTS item_claim_summary AS
SELECT i.item_id,
       i.type,
       i.status AS item_status,
       COUNT(c.claim_id) AS total_claims,
       COUNT(c.claim_id) FILTER (WHERE c.status = 'pending')  AS pending_claims,
       COUNT(c.claim_id) FILTER (WHERE c.status = 'approved') AS approved_claims,
       COUNT(c.claim_id) FILTER (WHERE c.status = 'rejected') AS rejected_claims
FROM item i
LEFT JOIN claim c ON c.item_id = i.item_id
GROUP BY i.item_id, i.type, i.status;

CREATE UNIQUE INDEX IF NOT EXISTS ux_item_claim_summary_item_id
    ON item_claim_summary(item_id);

-- A function returning a value.
CREATE OR REPLACE FUNCTION user_claim_count(p_user_id INT)
RETURNS BIGINT
LANGUAGE plpgsql
AS $$
DECLARE
    v_count BIGINT;
BEGIN
    SELECT COUNT(*) INTO v_count
    FROM claim
    WHERE user_id = p_user_id;

    RETURN v_count;
END;
$$;

-- A stored procedure that changes an existing record.
CREATE OR REPLACE PROCEDURE approve_claim(p_claim_id INT)
LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE claim
    SET status = 'approved'
    WHERE claim_id = p_claim_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Claim % does not exist', p_claim_id;
    END IF;
END;
$$;

-- Indexes for the most common lookup paths.
CREATE INDEX IF NOT EXISTS idx_claim_user_id ON claim(user_id);
CREATE INDEX IF NOT EXISTS idx_claim_item_id ON claim(item_id);
CREATE INDEX IF NOT EXISTS idx_report_item_id ON report(item_id);
CREATE INDEX IF NOT EXISTS idx_item_status ON item(status);

REFRESH MATERIALIZED VIEW item_claim_summary;
