package com.seanergy.submarine.repository;

import com.seanergy.submarine.entity.TelemetrySnapshot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface TelemetryRepository extends JpaRepository<TelemetrySnapshot, Long> {

    /** Les N derniers snapshots (pour la page historique) */
    Page<TelemetrySnapshot> findAllByOrderByRecordedAtDesc(Pageable pageable);

    /** Snapshots dans une plage temporelle */
    List<TelemetrySnapshot> findByRecordedAtBetweenOrderByRecordedAtAsc(
            OffsetDateTime from, OffsetDateTime to);

    /** Profondeur moyenne sur les dernières N lignes */
    @Query(value = """
        SELECT AVG(depth)
        FROM (SELECT depth FROM telemetry_snapshot
              WHERE submarine_id = :subId
              ORDER BY recorded_at DESC
              LIMIT :n) sub
        """, nativeQuery = true)
    Double avgDepthLastN(@Param("subId") String subId, @Param("n") int n);

    /** Statistiques résumées pour la page historique */
    @Query(value = """
        SELECT
            COUNT(*)                  AS total,
            ROUND(AVG(depth)::numeric, 1)   AS avg_depth,
            ROUND(MAX(depth)::numeric, 1)   AS max_depth,
            ROUND(AVG(speed)::numeric, 1)   AS avg_speed,
            ROUND(MIN(battery_level)::numeric, 0) AS min_battery,
            ROUND(AVG(reactor_power)::numeric, 0) AS avg_reactor
        FROM telemetry_snapshot
        WHERE submarine_id = :subId
          AND recorded_at >= :since
        """, nativeQuery = true)
    Object[] statsSince(@Param("subId") String subId, @Param("since") OffsetDateTime since);

    /** Compte les snapshots par statut global sur les dernières 24h */
    @Query(value = """
        SELECT global_status, COUNT(*) AS cnt
        FROM telemetry_snapshot
        WHERE submarine_id = :subId
          AND recorded_at >= NOW() - INTERVAL '24 hours'
        GROUP BY global_status
        ORDER BY cnt DESC
        """, nativeQuery = true)
    List<Object[]> statusDistribution(@Param("subId") String subId);
}
