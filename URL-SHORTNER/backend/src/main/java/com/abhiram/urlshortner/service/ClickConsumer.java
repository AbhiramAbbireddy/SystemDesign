package com.abhiram.urlshortner.service;

import com.abhiram.urlshortner.model.ClickAnalytics;
import com.abhiram.urlshortner.repository.ClickRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ClickConsumer {

    @Autowired
    private ClickRepository repo;

    @KafkaListener(topics = "clicks")
    public void consume(String shortCode) {

        String bucket = getCurrentMinuteBucket();

        ClickAnalytics data = repo
                .findByShortCodeAndTimeBucket(shortCode, bucket)
                .orElse(null);

        if (data == null) {
            data = new ClickAnalytics();
            data.setShortCode(shortCode);
            data.setTimeBucket(bucket);
            data.setCount(1L);
        } else {
            data.setCount(data.getCount() + 1);
        }

        repo.save(data);
    }

    private String getCurrentMinuteBucket() {
        return java.time.LocalDateTime.now()
                .withSecond(0)
                .withNano(0)
                .toString();
    }
}
