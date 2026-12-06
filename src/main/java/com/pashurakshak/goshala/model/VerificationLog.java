package com.pashurakshak.goshala.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "verification_logs")
public class VerificationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id")
    private VerificationSession session;

    @Column(name = "tag_id", nullable = false, length = 64)
    private String tagId;

    /** VALID | FOREIGN | UNKNOWN */
    @Column(nullable = false, length = 16)
    private String status;

    @Column(name = "owner_goshala_code", length = 16)
    private String ownerGoshalaCode;

    @Column(name = "scanned_at", nullable = false)
    private Instant scannedAt;

    public Long getId() { return id; }
    public VerificationSession getSession() { return session; }
    public void setSession(VerificationSession s) { this.session = s; }
    public String getTagId() { return tagId; }
    public void setTagId(String t) { this.tagId = t; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public String getOwnerGoshalaCode() { return ownerGoshalaCode; }
    public void setOwnerGoshalaCode(String c) { this.ownerGoshalaCode = c; }
    public Instant getScannedAt() { return scannedAt; }
    public void setScannedAt(Instant t) { this.scannedAt = t; }
}
