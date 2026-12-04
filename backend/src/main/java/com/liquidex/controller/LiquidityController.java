package com.liquidex.controller;

import com.liquidex.dto.LiquiditySummaryDto;
import com.liquidex.model.BranchDocument;
import com.liquidex.service.ForecastService;
import com.liquidex.service.LiquidityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LiquidityController {

    private final LiquidityService liquidityService;
    private final ForecastService forecastService;

    public LiquidityController(LiquidityService liquidityService, ForecastService forecastService) {
        this.liquidityService = liquidityService;
        this.forecastService = forecastService;
    }

    @GetMapping("/summary")
    public ResponseEntity<LiquiditySummaryDto> getSummary() {
        return ResponseEntity.ok(liquidityService.getSummary());
    }

    @GetMapping("/branches")
    public ResponseEntity<Map<String, Object>> getBranches() {
        List<BranchDocument> branches = liquidityService.getAllBranchDocuments();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("branches", branches);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/branches")
    public ResponseEntity<?> createBranch(@RequestBody BranchDocument doc) {
        try {
            BranchDocument created = liquidityService.createBranch(doc);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/branches/{id}")
    public ResponseEntity<?> updateBranch(@PathVariable String id, @RequestBody BranchDocument doc) {
        try {
            BranchDocument updated = liquidityService.updateBranch(id, doc);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/branches/{id}")
    public ResponseEntity<Void> deleteBranch(@PathVariable String id) {
        liquidityService.deleteBranch(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/forecast")
    public ResponseEntity<Map<String, Object>> getForecast() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("forecast", forecastService.getForecast());
        return ResponseEntity.ok(response);
    }
}
