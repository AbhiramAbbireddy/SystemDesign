package com.abhiram.urlshortner.dto;

import java.time.LocalDateTime;

public record ShortUrlResponse(
        String shortCode,
        String shortUrl,
        String longUrl,
        LocalDateTime createdAt,
        Long totalClicks
) {
}
