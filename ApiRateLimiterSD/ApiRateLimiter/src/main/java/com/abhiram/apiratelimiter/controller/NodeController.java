package com.abhiram.apiratelimiter.controller;

import com.abhiram.apiratelimiter.service.RateLimiterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/node")
public class NodeController {

    private final RateLimiterService service;

    public NodeController(RateLimiterService service){
        this.service=service;
    }

    @GetMapping("/check")
    public ResponseEntity<String> check(@RequestParam String userId){

        boolean allowed = service.allow(userId);

        if(allowed){
            return ResponseEntity.ok("Allowed");
        } else {
            return ResponseEntity.status(429).body("Rejected");
        }
    }
}
