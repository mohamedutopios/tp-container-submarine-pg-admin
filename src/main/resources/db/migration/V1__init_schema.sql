-- =============================================================================
-- V1__init_schema.sql
-- Schéma initial du dashboard de monitoring sous-marin
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Snapshots télémétrie — une ligne sauvegardée chaque seconde
-- -----------------------------------------------------------------------------
CREATE TABLE telemetry_snapshot (
    id               BIGSERIAL PRIMARY KEY,
    recorded_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- Identité
    submarine_id     VARCHAR(20)  NOT NULL,
    mission_name     VARCHAR(100),
    global_status    VARCHAR(20)  NOT NULL,

    -- Navigation
    depth            NUMERIC(8,2) NOT NULL,
    speed            NUMERIC(6,2) NOT NULL,
    heading          NUMERIC(6,2) NOT NULL,
    latitude         NUMERIC(10,6),
    longitude        NUMERIC(10,6),
    navigation_mode  VARCHAR(20),

    -- Propulsion
    reactor_power    INTEGER      NOT NULL,
    reactor_status   VARCHAR(20),
    turbine_rpm      INTEGER,
    coolant_temp     NUMERIC(6,2),

    -- Atmosphère
    oxygen_level     NUMERIC(6,3) NOT NULL,
    co2_level        NUMERIC(6,4) NOT NULL,
    hull_pressure    NUMERIC(8,3),
    internal_temp    NUMERIC(5,2),
    humidity         NUMERIC(5,2),

    -- Énergie
    battery_level    INTEGER      NOT NULL,
    power_consumption NUMERIC(8,2),
    power_generation  NUMERIC(8,2),
    power_source     VARCHAR(20),

    -- Communications
    comm_status      VARCHAR(20),
    signal_strength  INTEGER
);

-- Index pour les requêtes temporelles fréquentes
CREATE INDEX idx_telemetry_recorded_at ON telemetry_snapshot (recorded_at DESC);
CREATE INDEX idx_telemetry_submarine   ON telemetry_snapshot (submarine_id, recorded_at DESC);
CREATE INDEX idx_telemetry_status      ON telemetry_snapshot (global_status, recorded_at DESC);

-- -----------------------------------------------------------------------------
-- Alertes — une ligne par alerte déclenchée
-- -----------------------------------------------------------------------------
CREATE TABLE alert_event (
    id             BIGSERIAL PRIMARY KEY,
    triggered_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    resolved_at    TIMESTAMPTZ,

    submarine_id   VARCHAR(20)  NOT NULL,
    code           VARCHAR(30)  NOT NULL,
    message        TEXT         NOT NULL,
    severity       VARCHAR(20)  NOT NULL,   -- INFO | WARNING | CRITICAL
    system_name    VARCHAR(50)
);

CREATE INDEX idx_alert_triggered   ON alert_event (triggered_at DESC);
CREATE INDEX idx_alert_submarine   ON alert_event (submarine_id, triggered_at DESC);
CREATE INDEX idx_alert_severity    ON alert_event (severity, triggered_at DESC);
CREATE INDEX idx_alert_unresolved  ON alert_event (resolved_at) WHERE resolved_at IS NULL;

-- -----------------------------------------------------------------------------
-- Contacts sonar — détections associées à un snapshot
-- -----------------------------------------------------------------------------
CREATE TABLE sonar_contact (
    id              BIGSERIAL PRIMARY KEY,
    snapshot_id     BIGINT NOT NULL REFERENCES telemetry_snapshot(id) ON DELETE CASCADE,
    detected_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    contact_ref     VARCHAR(20) NOT NULL,
    contact_type    VARCHAR(20),   -- SURFACE | SUBMARINE | UNKNOWN
    bearing         NUMERIC(6,2),
    distance        NUMERIC(10,2),
    threat_level    VARCHAR(20)    -- NONE | LOW | MEDIUM | HIGH
);

CREATE INDEX idx_sonar_snapshot ON sonar_contact (snapshot_id);
CREATE INDEX idx_sonar_threat   ON sonar_contact (threat_level, detected_at DESC);
