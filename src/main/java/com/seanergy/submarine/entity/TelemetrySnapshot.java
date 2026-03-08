package com.seanergy.submarine.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité JPA mappée sur la table telemetry_snapshot.
 * Un snapshot est persisté toutes les N secondes par le simulateur.
 */
@Entity
@Table(name = "telemetry_snapshot")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TelemetrySnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recorded_at", nullable = false)
    private OffsetDateTime recordedAt;

    // ── Identité ─────────────────────────────────────────────
    @Column(name = "submarine_id", nullable = false, length = 20)
    private String submarineId;

    @Column(name = "mission_name", length = 100)
    private String missionName;

    @Column(name = "global_status", nullable = false, length = 20)
    private String globalStatus;

    // ── Navigation ───────────────────────────────────────────
    @Column(name = "depth", nullable = false, precision = 8, scale = 2)
    private BigDecimal depth;

    @Column(name = "speed", nullable = false, precision = 6, scale = 2)
    private BigDecimal speed;

    @Column(name = "heading", nullable = false, precision = 6, scale = 2)
    private BigDecimal heading;

    @Column(name = "latitude", precision = 10, scale = 6)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 10, scale = 6)
    private BigDecimal longitude;

    @Column(name = "navigation_mode", length = 20)
    private String navigationMode;

    // ── Propulsion ───────────────────────────────────────────
    @Column(name = "reactor_power", nullable = false)
    private Integer reactorPower;

    @Column(name = "reactor_status", length = 20)
    private String reactorStatus;

    @Column(name = "turbine_rpm")
    private Integer turbineRpm;

    @Column(name = "coolant_temp", precision = 6, scale = 2)
    private BigDecimal coolantTemp;

    // ── Atmosphère ───────────────────────────────────────────
    @Column(name = "oxygen_level", nullable = false, precision = 6, scale = 3)
    private BigDecimal oxygenLevel;

    @Column(name = "co2_level", nullable = false, precision = 6, scale = 4)
    private BigDecimal co2Level;

    @Column(name = "hull_pressure", precision = 8, scale = 3)
    private BigDecimal hullPressure;

    @Column(name = "internal_temp", precision = 5, scale = 2)
    private BigDecimal internalTemp;

    @Column(name = "humidity", precision = 5, scale = 2)
    private BigDecimal humidity;

    // ── Énergie ──────────────────────────────────────────────
    @Column(name = "battery_level", nullable = false)
    private Integer batteryLevel;

    @Column(name = "power_consumption", precision = 8, scale = 2)
    private BigDecimal powerConsumption;

    @Column(name = "power_generation", precision = 8, scale = 2)
    private BigDecimal powerGeneration;

    @Column(name = "power_source", length = 20)
    private String powerSource;

    // ── Communications ───────────────────────────────────────
    @Column(name = "comm_status", length = 20)
    private String commStatus;

    @Column(name = "signal_strength")
    private Integer signalStrength;

    // ── Relations ────────────────────────────────────────────
    @OneToMany(mappedBy = "snapshot", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<SonarContactEntity> sonarContacts = new ArrayList<>();
}
