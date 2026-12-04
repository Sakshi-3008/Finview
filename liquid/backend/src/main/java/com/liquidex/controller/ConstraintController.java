package com.liquidex.controller;

import com.liquidex.dto.ConstraintDto;
import com.liquidex.service.ConstraintService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/constraints")
public class ConstraintController {

    private final ConstraintService constraintService;

    public ConstraintController(ConstraintService constraintService) {
        this.constraintService = constraintService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getConstraints() {
        List<ConstraintDto> constraints = constraintService.getAllConstraints();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("constraints", constraints);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createConstraint(@Valid @RequestBody ConstraintDto dto) {
        ConstraintDto created = constraintService.createConstraint(dto);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("constraint", created);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{code}")
    public ResponseEntity<Map<String, Object>> updateConstraint(@PathVariable String code, @RequestBody ConstraintDto dto) {
        ConstraintDto updated = constraintService.updateConstraint(code, dto);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("constraint", updated);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Map<String, Object>> deleteConstraint(@PathVariable String code) {
        constraintService.deleteConstraint(code);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Constraint deleted");
        return ResponseEntity.ok(response);
    }
}
