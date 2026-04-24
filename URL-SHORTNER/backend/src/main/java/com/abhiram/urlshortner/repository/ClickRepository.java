package com.abhiram.urlshortner.repository;

import com.abhiram.urlshortner.model.ClickAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClickRepository extends JpaRepository<ClickAnalytics, Long> {

    Optional<ClickAnalytics> findByShortCodeAndTimeBucket(String shortCode, String timeBucket);

    List<ClickAnalytics> findByShortCodeOrderByTimeBucketAsc(String shortCode);

    @Query("select coalesce(sum(c.count), 0) from ClickAnalytics c where c.shortCode = :shortCode")
    Long getTotalClicksByShortCode(@Param("shortCode") String shortCode);
}
