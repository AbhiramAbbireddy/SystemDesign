package com.abhiram.apiratelimiter.model;

public class TokenBucket {
    public int tokens;
    public long lastRefill;

    public TokenBucket(int tokens,long time){
        this.tokens=tokens;
        this.lastRefill=time;
    }
}
