package com.abhiram.urlshortner.dto;

import java.time.LocalDateTime;
import java.util.List;

public record UrlAnalyticsResponse(
        String shortCode,
        String shortUrl,
        String longUrl,
        LocalDateTime createdAt,
        Long totalClicks,
        List<ClickPointResponse> clicksTimeline
) {
}
