package com.abhiram.apiratelimiter.repository;

import com.abhiram.apiratelimiter.model.TokenBucket;
import java.util.concurrent.ConcurrentHashMap;

public class Repo {
    public ConcurrentHashMap<String,TokenBucket> map=new ConcurrentHashMap<>();
}
