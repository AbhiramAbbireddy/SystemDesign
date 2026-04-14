package com.abhiram.urlshortner.service;

import com.abhiram.urlshortner.model.UrlMapping;
import com.abhiram.urlshortner.repository.UrlRepository;
import com.abhiram.urlshortner.util.ShortCodeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UrlService {

    @Autowired
    private UrlRepository repo;

    @Autowired
    private StringRedisTemplate redis;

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

        return shortCode;
    }

    public String getLongUrl(String shortCode) {
        String cached = redis.opsForValue().get(shortCode);

        if (cached != null) {
            System.out.println("From Redis ⚡");
            return cached;
        }


        String longUrl = repo.findByShortCode(shortCode)
                .map(UrlMapping::getLongUrl)
                .orElseThrow();


        redis.opsForValue().set(shortCode, longUrl);

        return longUrl;
    }
}
