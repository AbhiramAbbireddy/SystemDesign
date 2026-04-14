package com.abhiram.urlshortner.controller;

import com.abhiram.urlshortner.service.UrlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class UrlController {

    @Autowired
    private UrlService service;

    @PostMapping("/shorten")
    public String shorten(@RequestBody String longUrl) {
        return service.createShortUrl(longUrl);
    }

    @GetMapping("/{shortCode:[a-zA-Z0-9]{7}}")
    public ResponseEntity<?> redirect(@PathVariable String shortCode) {

        String longUrl = service.getLongUrl(shortCode);

        if (longUrl == null) {
            return ResponseEntity.status(404).body("URL not found");
        }

        return ResponseEntity.status(302)
                .header("Location", longUrl)
                .build();
    }
}
