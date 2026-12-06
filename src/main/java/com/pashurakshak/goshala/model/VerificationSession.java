package com.pashurakshak.goshala.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "verification_sessions")
public class VerificationSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goshala_id")
    private Goshala goshala;

    @Column(name = "total_scans", nullable = false)
    private int totalScans;

    @Column(name = "valid_count", nullable = false)
    private int validCount;

    @Column(name = "invalid_count", nullable = false)
    private int invalidCount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Goshala getGoshala() { return goshala; }
    public void setGoshala(Goshala g) { this.goshala = g; }
    public int getTotalScans() { return totalScans; }
    public void setTotalScans(int v) { this.totalScans = v; }
    public int getValidCount() { return validCount; }
    public void setValidCount(int v) { this.validCount = v; }
    public int getInvalidCount() { return invalidCount; }
    public void setInvalidCount(int v) { this.invalidCount = v; }
    public Instant getCreatedAt() { return createdAt; }
}
