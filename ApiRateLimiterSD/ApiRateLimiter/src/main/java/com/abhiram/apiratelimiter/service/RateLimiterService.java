package com.abhiram.apiratelimiter.service;

import com.abhiram.apiratelimiter.model.TokenBucket;
import com.abhiram.apiratelimiter.repository.Repo;
import org.springframework.stereotype.Service;

@Service
public class RateLimiterService {

    private final int MAX=10;
    private final int REFILL=5;

    private Repo repo=new Repo();

    public boolean allow(String userId){

        repo.map.putIfAbsent(userId,
                new TokenBucket(MAX,System.currentTimeMillis())
        );

        TokenBucket b=repo.map.get(userId);

        synchronized(b){

            long now=System.currentTimeMillis();
            long elapsed=(now-b.lastRefill)/1000;
            int add=(int)(elapsed/REFILL);

            if(add>0){
                b.tokens=Math.min(MAX,b.tokens+add);
                b.lastRefill=now;
            }

            if(b.tokens>0){
                b.tokens--;
                return true;
            }
            return false;
        }
    }
}
