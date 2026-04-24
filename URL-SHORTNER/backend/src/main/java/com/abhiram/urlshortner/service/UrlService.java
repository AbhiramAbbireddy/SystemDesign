package com.abhiram.urlshortner.service;

import com.abhiram.urlshortner.dto.ClickPointResponse;
import com.abhiram.urlshortner.dto.ShortUrlResponse;
import com.abhiram.urlshortner.dto.UrlAnalyticsResponse;
import com.abhiram.urlshortner.model.ClickAnalytics;
import com.abhiram.urlshortner.model.UrlMapping;
import com.abhiram.urlshortner.repository.ClickRepository;
import com.abhiram.urlshortner.repository.UrlRepository;
import com.abhiram.urlshortner.util.ShortCodeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

@Service
public class UrlService {

    @Autowired
    private UrlRepository repo;

    @Autowired
    private ClickRepository clickRepository;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public ShortUrlResponse createShortUrl(String longUrl) {
        String normalizedUrl = normalizeUrl(longUrl);

        if (!isValidUrl(normalizedUrl)) {
            throw new IllegalArgumentException("Please enter a valid URL.");
        }

        String shortCode;

        do {
            shortCode = ShortCodeGenerator.generate();
        } while (repo.findByShortCode(shortCode).isPresent());

        UrlMapping entity = new UrlMapping();
        entity.setLongUrl(normalizedUrl);
        entity.setShortCode(shortCode);
        entity.setCreatedAt(LocalDateTime.now());

        repo.save(entity);
        redis.opsForValue().set(shortCode, normalizedUrl, 10, TimeUnit.MINUTES);

        return toShortUrlResponse(entity);
    }

    public String getLongUrl(String shortCode) {
        String cached = redis.opsForValue().get(shortCode);

        if (cached != null) {
            System.out.println("CACHE HIT -> " + shortCode);
            kafkaTemplate.send("clicks", shortCode);
            return cached;
        }

        System.out.println("CACHE MISS -> DB -> " + shortCode);

        String longUrl = repo.findByShortCode(shortCode)
                .map(UrlMapping::getLongUrl)
                .orElse(null);

        if (longUrl != null) {
            redis.opsForValue().set(shortCode, longUrl, 10, TimeUnit.MINUTES);
            kafkaTemplate.send("clicks", shortCode);
        }

        return longUrl;
    }

    public List<ShortUrlResponse> getRecentUrls() {
        return repo.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toShortUrlResponse)
                .toList();
    }

    public UrlAnalyticsResponse getAnalytics(String shortCode) {
        UrlMapping mapping = repo.findByShortCode(shortCode)
                .orElseThrow(() -> new IllegalArgumentException("Short URL not found."));

        List<ClickPointResponse> timeline = clickRepository.findByShortCodeOrderByTimeBucketAsc(shortCode)
                .stream()
                .map(this::toClickPointResponse)
                .toList();

        return new UrlAnalyticsResponse(
                mapping.getShortCode(),
                buildShortUrl(mapping.getShortCode()),
                mapping.getLongUrl(),
                mapping.getCreatedAt(),
                getTotalClicks(mapping.getShortCode()),
                timeline
        );
    }

    private ShortUrlResponse toShortUrlResponse(UrlMapping mapping) {
        return new ShortUrlResponse(
                mapping.getShortCode(),
                buildShortUrl(mapping.getShortCode()),
                mapping.getLongUrl(),
                mapping.getCreatedAt(),
                getTotalClicks(mapping.getShortCode())
        );
    }

    private ClickPointResponse toClickPointResponse(ClickAnalytics analytics) {
        return new ClickPointResponse(analytics.getTimeBucket(), analytics.getCount());
    }

    private Long getTotalClicks(String shortCode) {
        return clickRepository.getTotalClicksByShortCode(shortCode);
    }

    private String buildShortUrl(String shortCode) {
        return String.format(Locale.ROOT, "%s/%s", baseUrl.replaceAll("/+$", ""), shortCode);
    }

    private String normalizeUrl(String rawUrl) {
        if (rawUrl == null) {
            return "";
        }

        String trimmed = rawUrl.trim();

        if (trimmed.isEmpty()) {
            return trimmed;
        }

        if (!trimmed.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*")) {
            return "https://" + trimmed;
        }

        return trimmed;
    }

    private boolean isValidUrl(String value) {
        try {
            URI uri = new URI(value);
            return uri.getScheme() != null && uri.getHost() != null;
        } catch (URISyntaxException ex) {
            return false;
        }
    }
}
