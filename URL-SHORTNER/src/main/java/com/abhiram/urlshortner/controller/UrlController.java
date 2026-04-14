package com.abhiram.urlshortner.controller;

import com.abhiram.urlshortner.service.UrlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class UrlController {

    @Autowired
    private UrlService service;

    @PostMapping("/shorten")
    public String shorten(@RequestBody String url) {
        return service.createShortUrl(url);
    }

    @GetMapping("/{code}")
    public ResponseEntity<?> redirect(@PathVariable String code) {
        String longUrl = service.getLongUrl(code);
        return ResponseEntity.status(302)
                .location(URI.create(longUrl))
                .build();
    }
}
