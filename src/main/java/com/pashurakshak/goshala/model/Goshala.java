package com.pashurakshak.goshala.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "goshalas")
public class Goshala {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 16)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "image_url", length = 600)
    private String imageUrl;

    @Column(name = "declared_cow_count", nullable = false)
    private int declaredCowCount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public int getDeclaredCowCount() { return declaredCowCount; }
    public void setDeclaredCowCount(int c) { this.declaredCowCount = c; }
    public Instant getCreatedAt() { return createdAt; }
}
