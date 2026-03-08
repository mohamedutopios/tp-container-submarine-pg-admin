package com.seanergy.submarine.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * DTO assemblé par HistoryService pour la vue historique.
 */
@Data
@Builder
public class TelemetryHistoryView {

    private String submarineId;
    private String submarineName;

    // ── Statistiques 24h ──────────────────────────────────────
    private long   totalSnapshots;
    private double avgDepth;
    private double maxDepth;
    private double avgSpeed;
    private int    minBattery;
    private int    avgReactorPower;

    // ── Distribution des statuts ──────────────────────────────
    private Map<String, Long> statusDistribution;   // NOMINAL→540, WARNING→30…

    // ── Distribution des alertes par sévérité ─────────────────
    private Map<String, Long> alertSeverityCount;   // CRITICAL→5, WARNING→12…

    // ── Derniers snapshots (tableau paginé) ───────────────────
    private List<SnapshotRow> recentSnapshots;
    private int currentPage;
    private int totalPages;
    private long totalElements;

    // ── Alertes récentes ──────────────────────────────────────
    private List<AlertRow> recentAlerts;

    @Data @Builder
    public static class SnapshotRow {
        private Long   id;
        private String recordedAt;
        private String globalStatus;
        private double depth;
        private double speed;
        private double heading;
        private int    reactorPower;
        private double oxygenLevel;
        private double co2Level;
        private int    batteryLevel;
        private String commStatus;
        private String navigationMode;
    }

    @Data @Builder
    public static class AlertRow {
        private Long   id;
        private String triggeredAt;
        private String resolvedAt;
        private String code;
        private String message;
        private String severity;
        private String systemName;
        private boolean resolved;
    }
}
