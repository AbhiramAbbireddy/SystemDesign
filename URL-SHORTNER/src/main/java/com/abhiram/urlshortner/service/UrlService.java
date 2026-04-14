package com.abhiram.urlshortner.service;

import com.abhiram.urlshortner.model.UrlMapping;
import com.abhiram.urlshortner.repository.UrlRepository;
import com.abhiram.urlshortner.util.ShortCodeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class UrlService {

    @Autowired
    private UrlRepository repo;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public String createShortUrl(String longUrl) {

        String shortCode;

        do {
            shortCode = ShortCodeGenerator.generate();
        } while (repo.findByShortCode(shortCode).isPresent());

        UrlMapping entity = new UrlMapping();
        entity.setLongUrl(longUrl);
        entity.setShortCode(shortCode);
        entity.setCreatedAt(LocalDateTime.now());

        repo.save(entity);

        redis.opsForValue().set(shortCode, longUrl, 10, TimeUnit.MINUTES);

        return shortCode;
    }

    public String getLongUrl(String shortCode) {
        String cached = redis.opsForValue().get(shortCode);

        if (cached != null) {
            kafkaTemplate.send("clicks", shortCode);
            return cached;
        }

        return repo.findByShortCode(shortCode)
                .map(url -> {
                    redis.opsForValue().set(shortCode, url.getLongUrl());
                    kafkaTemplate.send("clicks", shortCode);
                    return url.getLongUrl();
                })
                .orElse(null);
    }
}