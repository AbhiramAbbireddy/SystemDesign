package com.abhiram.urlshortner.repository;

import com.abhiram.urlshortner.model.ClickAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClickRepository extends JpaRepository<ClickAnalytics, Long> {

    Optional<ClickAnalytics> findByShortCodeAndTimeBucket(String shortCode, String timeBucket);
}
