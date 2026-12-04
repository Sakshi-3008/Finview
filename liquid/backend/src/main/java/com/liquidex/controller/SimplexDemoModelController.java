package com.liquidex.controller;

import com.liquidex.model.SimplexDemoModelDocument;
import com.liquidex.simplex.model.SimplexSolution;
import com.liquidex.simplex.service.SimplexDemoModelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/simplex/models")
public class SimplexDemoModelController {

    private final SimplexDemoModelService modelService;

    public SimplexDemoModelController(SimplexDemoModelService modelService) {
        this.modelService = modelService;
    }

    @GetMapping
    public ResponseEntity<List<SimplexDemoModelDocument>> getAllModels() {
        return ResponseEntity.ok(modelService.getAllModels());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SimplexDemoModelDocument> getModelById(@PathVariable String id) {
        return modelService.getModelById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createModel(@RequestBody SimplexDemoModelDocument doc) {
        try {
            SimplexDemoModelDocument created = modelService.createModel(doc);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateModel(@PathVariable String id, @RequestBody SimplexDemoModelDocument doc) {
        try {
            SimplexDemoModelDocument updated = modelService.updateModel(id, doc);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModel(@PathVariable String id) {
        modelService.deleteModel(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/solve")
    public ResponseEntity<?> solveModel(@PathVariable String id) {
        try {
            SimplexSolution solution = modelService.solveModel(id);
            return ResponseEntity.ok(solution);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
