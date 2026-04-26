-- RigSight initial schema
-- V1__init_schema.sql

CREATE TYPE equipment_type AS ENUM ('PUMP', 'PIPELINE', 'TANK');
CREATE TYPE equipment_status AS ENUM ('ACTIVE', 'WARNING', 'CRITICAL', 'OFFLINE');
CREATE TYPE alert_type AS ENUM ('TEMPERATURE', 'PRESSURE', 'FLOW');
CREATE TYPE alert_severity AS ENUM ('LOW', 'MEDIUM', 'HIGH');
CREATE TYPE user_role AS ENUM ('OPERATOR', 'ENGINEER', 'ADMIN');

-- Users
CREATE TABLE app_user (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        user_role    NOT NULL DEFAULT 'OPERATOR',
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Equipment
CREATE TABLE equipment (
    id         BIGSERIAL      PRIMARY KEY,
    name       VARCHAR(200)   NOT NULL,
    type       equipment_type NOT NULL,
    location   VARCHAR(300)   NOT NULL,
    status     equipment_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

-- Threshold configuration per equipment type
CREATE TABLE threshold_config (
    id               BIGSERIAL      PRIMARY KEY,
    equipment_type   equipment_type NOT NULL UNIQUE,
    max_temperature  DOUBLE PRECISION NOT NULL,
    max_pressure     DOUBLE PRECISION NOT NULL,
    max_flow_rate    DOUBLE PRECISION NOT NULL
);

-- Sensor readings (time-series style)
CREATE TABLE sensor_reading (
    id            BIGSERIAL        PRIMARY KEY,
    equipment_id  BIGINT           NOT NULL REFERENCES equipment(id) ON DELETE CASCADE,
    timestamp     TIMESTAMPTZ      NOT NULL DEFAULT NOW(),
    temperature   DOUBLE PRECISION NOT NULL,
    pressure      DOUBLE PRECISION NOT NULL,
    flow_rate     DOUBLE PRECISION NOT NULL
);

CREATE INDEX idx_reading_equipment_ts ON sensor_reading(equipment_id, timestamp DESC);

-- Alerts
CREATE TABLE alert (
    id            BIGSERIAL      PRIMARY KEY,
    equipment_id  BIGINT         NOT NULL REFERENCES equipment(id) ON DELETE CASCADE,
    type          alert_type     NOT NULL,
    severity      alert_severity NOT NULL,
    message       VARCHAR(500)   NOT NULL,
    timestamp     TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    resolved      BOOLEAN        NOT NULL DEFAULT FALSE,
    resolved_at   TIMESTAMPTZ,
    resolved_by   VARCHAR(100)
);

CREATE INDEX idx_alert_equipment ON alert(equipment_id);
CREATE INDEX idx_alert_resolved  ON alert(resolved, timestamp DESC);
