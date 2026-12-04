package com.liquidex.controller;

import com.liquidex.dto.DecisionHistoryDto;
import com.liquidex.service.DecisionHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/history")
public class DecisionHistoryController {

    private final DecisionHistoryService decisionHistoryService;

    public DecisionHistoryController(DecisionHistoryService decisionHistoryService) {
        this.decisionHistoryService = decisionHistoryService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getHistory() {
        List<DecisionHistoryDto> history = decisionHistoryService.getHistory();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("history", history);
        return ResponseEntity.ok(response);
    }
}
