CREATE TABLE capabilities (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(50) NOT NULL,
    description VARCHAR(90) NOT NULL
);

CREATE UNIQUE INDEX uq_capabilities_lower_name ON capabilities (lower(name));

CREATE TABLE capability_technologies (
    capability_id BIGINT NOT NULL REFERENCES capabilities (id),
    technology_id BIGINT NOT NULL,
    PRIMARY KEY (capability_id, technology_id)
);
