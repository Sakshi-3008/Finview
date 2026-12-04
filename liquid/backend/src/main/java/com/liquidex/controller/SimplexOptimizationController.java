package com.liquidex.controller;

import com.liquidex.simplex.model.LpModel;
import com.liquidex.simplex.model.SimplexSolution;
import com.liquidex.simplex.service.SimplexOptimizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/optimization/simplex")
public class SimplexOptimizationController {

    private final SimplexOptimizationService simplexService;

    public SimplexOptimizationController(SimplexOptimizationService simplexService) {
        this.simplexService = simplexService;
    }

    @PostMapping("/solve")
    public ResponseEntity<SimplexSolution> solve(@RequestBody(required = false) LpModel model) {
        SimplexSolution solution = simplexService.solve(model);
        return ResponseEntity.ok(solution);
    }

    @GetMapping("/default-model")
    public ResponseEntity<LpModel> getDefaultModel() {
        LpModel defaultModel = simplexService.buildDefaultLpModel();
        return ResponseEntity.ok(defaultModel);
    }
}
