package com.seanergy.submarine.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Entité JPA mappée sur la table alert_event.
 * Chaque alerte déclenchée est persistée indépendamment.
 */
@Entity
@Table(name = "alert_event")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AlertEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "triggered_at", nullable = false)
    private OffsetDateTime triggeredAt;

    @Column(name = "resolved_at")
    private OffsetDateTime resolvedAt;

    @Column(name = "submarine_id", nullable = false, length = 20)
    private String submarineId;

    @Column(name = "code", nullable = false, length = 30)
    private String code;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "severity", nullable = false, length = 20)
    private String severity;

    @Column(name = "system_name", length = 50)
    private String systemName;

    public boolean isResolved() {
        return resolvedAt != null;
    }
}
