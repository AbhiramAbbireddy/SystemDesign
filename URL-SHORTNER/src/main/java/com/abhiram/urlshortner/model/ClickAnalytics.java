package com.abhiram.urlshortner.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class ClickAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String shortCode;
    private String timeBucket;
    private Long count;

}
