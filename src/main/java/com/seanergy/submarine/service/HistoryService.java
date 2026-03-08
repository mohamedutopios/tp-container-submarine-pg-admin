package com.seanergy.submarine.service;

import com.seanergy.submarine.entity.AlertEvent;
import com.seanergy.submarine.entity.TelemetrySnapshot;
import com.seanergy.submarine.model.TelemetryHistoryView;
import com.seanergy.submarine.model.TelemetryHistoryView.AlertRow;
import com.seanergy.submarine.model.TelemetryHistoryView.SnapshotRow;
import com.seanergy.submarine.repository.AlertRepository;
import com.seanergy.submarine.repository.TelemetryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HistoryService {

    private static final String SUBMARINE_ID = "SNA-S621";
    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final TelemetryRepository telemetryRepository;
    private final AlertRepository     alertRepository;

    public TelemetryHistoryView buildHistoryView(int page, int size) {

        // ── Snapshots paginés ──────────────────────────────────
        Page<TelemetrySnapshot> snapPage = telemetryRepository
            .findAllByOrderByRecordedAtDesc(PageRequest.of(page, size));

        List<SnapshotRow> rows = snapPage.getContent().stream()
            .map(this::toSnapshotRow)
            .toList();

        // ── Statistiques 24h ───────────────────────────────────
        OffsetDateTime since24h = OffsetDateTime.now().minusHours(24);
        Object[] stats = telemetryRepository.statsSince(SUBMARINE_ID, since24h);

        double avgDepth = 0, maxDepth = 0, avgSpeed = 0;
        int minBattery = 100, avgReactor = 0;
        long total = snapPage.getTotalElements();

        if (stats != null && stats[0] != null) {
            total      = toLong(stats[0]);
            avgDepth   = toDouble(stats[1]);
            maxDepth   = toDouble(stats[2]);
            avgSpeed   = toDouble(stats[3]);
            minBattery = (int) toDouble(stats[4]);
            avgReactor = (int) toDouble(stats[5]);
        }

        // ── Distribution des statuts ───────────────────────────
        Map<String, Long> statusDist = new LinkedHashMap<>();
        for (Object[] row : telemetryRepository.statusDistribution(SUBMARINE_ID)) {
            statusDist.put((String) row[0], toLong(row[1]));
        }

        // ── Distribution des alertes ───────────────────────────
        Map<String, Long> alertDist = new LinkedHashMap<>();
        for (Object[] row : alertRepository.countBySeverityLast24h(SUBMARINE_ID)) {
            alertDist.put((String) row[0], toLong(row[1]));
        }

        // ── Alertes récentes ───────────────────────────────────
        List<AlertRow> alertRows = alertRepository
            .findTop20BySubmarineIdOrderByTriggeredAtDesc(SUBMARINE_ID)
            .stream()
            .map(this::toAlertRow)
            .toList();

        return TelemetryHistoryView.builder()
            .submarineId(SUBMARINE_ID)
            .submarineName("S621 — AMÉTHYSTE")
            .totalSnapshots(total)
            .avgDepth(avgDepth)
            .maxDepth(maxDepth)
            .avgSpeed(avgSpeed)
            .minBattery(minBattery)
            .avgReactorPower(avgReactor)
            .statusDistribution(statusDist)
            .alertSeverityCount(alertDist)
            .recentSnapshots(rows)
            .currentPage(page)
            .totalPages(snapPage.getTotalPages())
            .totalElements(snapPage.getTotalElements())
            .recentAlerts(alertRows)
            .build();
    }

    // ── Mappers ───────────────────────────────────────────────

    private SnapshotRow toSnapshotRow(TelemetrySnapshot s) {
        return SnapshotRow.builder()
            .id(s.getId())
            .recordedAt(s.getRecordedAt().format(FMT))
            .globalStatus(s.getGlobalStatus())
            .depth(s.getDepth().doubleValue())
            .speed(s.getSpeed().doubleValue())
            .heading(s.getHeading().doubleValue())
            .reactorPower(s.getReactorPower())
            .oxygenLevel(s.getOxygenLevel().doubleValue())
            .co2Level(s.getCo2Level().doubleValue())
            .batteryLevel(s.getBatteryLevel())
            .commStatus(s.getCommStatus())
            .navigationMode(s.getNavigationMode())
            .build();
    }

    private AlertRow toAlertRow(AlertEvent a) {
        return AlertRow.builder()
            .id(a.getId())
            .triggeredAt(a.getTriggeredAt().format(FMT))
            .resolvedAt(a.getResolvedAt() != null ? a.getResolvedAt().format(FMT) : null)
            .code(a.getCode())
            .message(a.getMessage())
            .severity(a.getSeverity())
            .systemName(a.getSystemName())
            .resolved(a.isResolved())
            .build();
    }

    private double toDouble(Object o) {
        if (o == null) return 0;
        if (o instanceof Number n) return n.doubleValue();
        try { return Double.parseDouble(o.toString()); } catch (Exception e) { return 0; }
    }

    private long toLong(Object o) {
        if (o == null) return 0;
        if (o instanceof Number n) return n.longValue();
        try { return Long.parseLong(o.toString()); } catch (Exception e) { return 0; }
    }
}
