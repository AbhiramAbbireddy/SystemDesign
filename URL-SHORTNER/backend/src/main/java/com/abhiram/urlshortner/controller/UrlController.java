package com.abhiram.urlshortner.controller;

import com.abhiram.urlshortner.dto.CreateShortUrlRequest;
import com.abhiram.urlshortner.dto.ShortUrlResponse;
import com.abhiram.urlshortner.dto.UrlAnalyticsResponse;
import com.abhiram.urlshortner.service.UrlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
public class UrlController {

    @Autowired
    private UrlService service;

    @PostMapping("/api/urls")
    public ResponseEntity<?> shorten(@RequestBody CreateShortUrlRequest request) {
        if (request == null || request.longUrl() == null || request.longUrl().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "URL is required."));
        }

        ShortUrlResponse response = service.createShortUrl(request.longUrl());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/urls")
    public List<ShortUrlResponse> getRecentUrls() {
        return service.getRecentUrls();
    }

    @GetMapping("/api/urls/{shortCode}/analytics")
    public ResponseEntity<?> getAnalytics(@PathVariable String shortCode) {
        try {
            UrlAnalyticsResponse response = service.getAnalytics(shortCode);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", ex.getMessage()));
        }
    }

    @GetMapping("/{shortCode:[a-zA-Z0-9]{7}}")
    public ResponseEntity<?> redirect(@PathVariable String shortCode) {
        String longUrl = service.getLongUrl(shortCode);

        if (longUrl == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("URL not found");
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(longUrl))
                .build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }
}
