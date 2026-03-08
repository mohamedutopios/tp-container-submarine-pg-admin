package com.seanergy.submarine.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Entité JPA mappée sur la table sonar_contact.
 */
@Entity
@Table(name = "sonar_contact")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SonarContactEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "snapshot_id", nullable = false)
    @ToString.Exclude
    private TelemetrySnapshot snapshot;

    @Column(name = "detected_at", nullable = false)
    private OffsetDateTime detectedAt;

    @Column(name = "contact_ref", nullable = false, length = 20)
    private String contactRef;

    @Column(name = "contact_type", length = 20)
    private String contactType;

    @Column(name = "bearing", precision = 6, scale = 2)
    private BigDecimal bearing;

    @Column(name = "distance", precision = 10, scale = 2)
    private BigDecimal distance;

    @Column(name = "threat_level", length = 20)
    private String threatLevel;
}
