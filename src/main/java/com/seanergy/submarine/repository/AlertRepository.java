package com.seanergy.submarine.repository;

import com.seanergy.submarine.entity.AlertEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<AlertEvent, Long> {

    /** Alertes non résolues pour un sous-marin */
    List<AlertEvent> findBySubmarineIdAndResolvedAtIsNullOrderByTriggeredAtDesc(String submarineId);

    /** Historique paginé */
    Page<AlertEvent> findBySubmarineIdOrderByTriggeredAtDesc(String submarineId, Pageable pageable);

    /** Alerte ouverte par code (pour éviter les doublons) */
    Optional<AlertEvent> findBySubmarineIdAndCodeAndResolvedAtIsNull(String submarineId, String code);

    /** Alertes critiques non résolues */
    @Query("""
        SELECT a FROM AlertEvent a
        WHERE a.submarineId = :subId
          AND a.severity = 'CRITICAL'
          AND a.resolvedAt IS NULL
        ORDER BY a.triggeredAt DESC
        """)
    List<AlertEvent> findOpenCritical(@Param("subId") String submarineId);

    /** Comptage par sévérité sur les dernières 24h */
    @Query(value = """
        SELECT severity, COUNT(*) AS cnt
        FROM alert_event
        WHERE submarine_id = :subId
          AND triggered_at >= NOW() - INTERVAL '24 hours'
        GROUP BY severity
        ORDER BY cnt DESC
        """, nativeQuery = true)
    List<Object[]> countBySeverityLast24h(@Param("subId") String submarineId);

    /** Alertes récentes pour l'affichage dashboard */
    List<AlertEvent> findTop20BySubmarineIdOrderByTriggeredAtDesc(String submarineId);

    /** Alertes dans une fenêtre temporelle */
    List<AlertEvent> findBySubmarineIdAndTriggeredAtBetweenOrderByTriggeredAtDesc(
            String submarineId, OffsetDateTime from, OffsetDateTime to);
}
