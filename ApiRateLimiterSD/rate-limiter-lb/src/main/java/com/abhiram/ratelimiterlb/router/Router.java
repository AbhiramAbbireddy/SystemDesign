package com.abhiram.ratelimiterlb.router;

import java.util.List;

public class Router {

    List<String> nodes=List.of(
            "http://localhost:8081",
            "http://localhost:8082",
            "http://localhost:8083"
    );

    public String getNode(String userId){
        int hash=Math.abs(userId.hashCode());
        return nodes.get(hash % nodes.size());
    }
}