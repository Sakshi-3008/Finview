package com.liquidex.controller;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final MongoTemplate mongoTemplate;

    public HealthController(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getHealth() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        
        boolean mongoConnected = false;
        try {
            mongoConnected = mongoTemplate.getDb() != null;
        } catch (Exception ignored) {}

        response.put("mongoConnected", mongoConnected);
        response.put("externalOptimizationConfigured", false);
        return ResponseEntity.ok(response);
    }
}
