package com.abhiram.urlshortner.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class UrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;

    @Column(unique = true)
    private String shortCode;
    private String longUrl;
    private LocalDateTime createdAt;

    public UrlMapping() {}

    public Long getId() { return id; }
    public String getShortCode() { return shortCode; }
    public String getLongUrl() { return longUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setShortCode(String shortCode) { this.shortCode = shortCode; }
    public void setLongUrl(String longUrl) { this.longUrl = longUrl; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}