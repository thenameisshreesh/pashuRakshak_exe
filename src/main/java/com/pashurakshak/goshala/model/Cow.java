package com.pashurakshak.goshala.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "cows")
public class Cow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goshala_id")
    private Goshala goshala;

    @Column(name = "tag_id", nullable = false, unique = true, length = 64)
    private String tagId;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 80)
    private String breed;

    @Column(name = "age_years")
    private Integer ageYears;

    @Column(length = 16)
    private String gender;

    @Column(name = "cow_condition", length = 32)
    private String condition;

    @Column(length = 500)
    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Goshala getGoshala() { return goshala; }
    public void setGoshala(Goshala g) { this.goshala = g; }
    public String getTagId() { return tagId; }
    public void setTagId(String t) { this.tagId = t; }
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getBreed() { return breed; }
    public void setBreed(String b) { this.breed = b; }
    public Integer getAgeYears() { return ageYears; }
    public void setAgeYears(Integer a) { this.ageYears = a; }
    public String getGender() { return gender; }
    public void setGender(String g) { this.gender = g; }
    public String getCondition() { return condition; }
    public void setCondition(String c) { this.condition = c; }
    public String getNotes() { return notes; }
    public void setNotes(String n) { this.notes = n; }
    public Instant getCreatedAt() { return createdAt; }
}
