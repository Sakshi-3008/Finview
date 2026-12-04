package com.liquidex.simplex.service;

import com.liquidex.model.SimplexDemoModelDocument;
import com.liquidex.repository.SimplexDemoModelRepository;
import com.liquidex.simplex.model.LpConstraint;
import com.liquidex.simplex.model.LpModel;
import com.liquidex.simplex.model.LpVariable;
import com.liquidex.simplex.model.SimplexSolution;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class SimplexDemoModelService {

    private final SimplexDemoModelRepository repository;
    private final SimplexOptimizationService optimizationService;

    public SimplexDemoModelService(SimplexDemoModelRepository repository,
            SimplexOptimizationService optimizationService) {
        this.repository = repository;
        this.optimizationService = optimizationService;
    }

    @PostConstruct
    public void seedDemoModelsIfEmpty() {
        if (repository.count() == 0) {
            seedFourDemoModels();
        }
    }

    public List<SimplexDemoModelDocument> getAllModels() {
        if (repository.count() == 0) {
            seedFourDemoModels();
        }
        return repository.findAll().stream()
                .filter(m -> com.finview.platform.security.BankContext.matchesCurrentBank(m.getBankId()))
                .toList();
    }

    public Optional<SimplexDemoModelDocument> getModelById(String id) {
        Optional<SimplexDemoModelDocument> opt = repository.findById(id);
        opt.ifPresent(m -> com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(m.getBankId(),
                "simplex model"));
        return opt;
    }

    public SimplexDemoModelDocument createModel(SimplexDemoModelDocument doc) {
        validateVariableCount(doc.getVariables());
        doc.setDemo(false);
        doc.setBankId(com.finview.platform.security.BankContext.resolveBankIdOrDefault("BANK-A"));
        return repository.save(doc);
    }

    public SimplexDemoModelDocument updateModel(String id, SimplexDemoModelDocument doc) {
        validateVariableCount(doc.getVariables());
        SimplexDemoModelDocument existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Simplex model not found with id: " + id));
        com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(existing.getBankId(),
                "simplex model");
        doc.setId(id);
        doc.setBankId(existing.getBankId() != null ? existing.getBankId()
                : com.finview.platform.security.BankContext.resolveBankIdOrDefault("BANK-A"));
        return repository.save(doc);
    }

    public void deleteModel(String id) {
        SimplexDemoModelDocument existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Simplex model not found with id: " + id));
        com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(existing.getBankId(),
                "simplex model");
        repository.deleteById(id);
    }

    public SimplexSolution solveModel(String id) {
        Optional<SimplexDemoModelDocument> docOpt = repository.findById(id);
        if (docOpt.isEmpty()) {
            throw new IllegalArgumentException("Simplex model not found with id: " + id);
        }
        SimplexDemoModelDocument doc = docOpt.get();
        com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(doc.getBankId(), "simplex model");
        LpModel model = new LpModel(doc.getObjectiveType(), doc.getVariables(), doc.getConstraints());
        return optimizationService.solve(model);
    }

    private void validateVariableCount(List<LpVariable> vars) {
        if (vars == null || vars.isEmpty()) {
            throw new IllegalArgumentException("Model must contain at least 1 decision variable.");
        }
        if (vars.size() > 3) {
            throw new IllegalArgumentException("Simplex Visualization supports a maximum of 3 decision variables.");
        }
    }

    private void seedFourDemoModels() {
        // MODEL 1 — TWO VARIABLE TREASURY
        SimplexDemoModelDocument m1 = new SimplexDemoModelDocument(
                "Cash vs T-Bill Allocation",
                "MAXIMIZE",
                Arrays.asList(
                        new LpVariable("Cash", 6.00, "Cash holding yield %", 0.0, 1000.0),
                        new LpVariable("TBill", 6.85, "Treasury Bill yield %", 0.0, 1000.0)),
                Arrays.asList(
                        new LpConstraint("Total Liquidity Limit", Arrays.asList(1.0, 1.0), "<=", 1000.0),
                        new LpConstraint("Minimum Cash Requirement", Arrays.asList(1.0, 0.0), ">=", 200.0),
                        new LpConstraint("Maximum T-Bill Limit", Arrays.asList(0.0, 1.0), "<=", 600.0),
                        new LpConstraint("Maximum Cash Cap", Arrays.asList(1.0, 0.0), "<=", 700.0)),
                true);

        // MODEL 2 — TWO VARIABLE COST MINIMIZATION
        SimplexDemoModelDocument m2 = new SimplexDemoModelDocument(
                "Funding Cost Minimization",
                "MINIMIZE",
                Arrays.asList(
                        new LpVariable("BorrowingA", 6.50, "Interbank Borrowing Rate A %", 0.0, 500.0),
                        new LpVariable("BorrowingB", 7.20, "Interbank Borrowing Rate B %", 0.0, 500.0)),
                Arrays.asList(
                        new LpConstraint("Total Required Funding", Arrays.asList(1.0, 1.0), ">=", 500.0),
                        new LpConstraint("Borrowing Line A Capacity", Arrays.asList(1.0, 0.0), "<=", 400.0),
                        new LpConstraint("Borrowing Line B Capacity", Arrays.asList(0.0, 1.0), "<=", 400.0)),
                true);

        // MODEL 3 — THREE VARIABLE TREASURY
        SimplexDemoModelDocument m3 = new SimplexDemoModelDocument(
                "Three Asset Liquidity Allocation",
                "MAXIMIZE",
                Arrays.asList(
                        new LpVariable("Cash", 6.00, "Cash reserves yield %", 0.0, 1000.0),
                        new LpVariable("T-Bill", 6.85, "T-Bills yield %", 0.0, 1000.0),
                        new LpVariable("Repo", 6.52, "Reverse Repo yield %", 0.0, 1000.0)),
                Arrays.asList(
                        new LpConstraint("Total Liquidity Limit", Arrays.asList(1.0, 1.0, 1.0), "<=", 1000.0),
                        new LpConstraint("Minimum Cash Buffer", Arrays.asList(1.0, 0.0, 0.0), ">=", 200.0),
                        new LpConstraint("Maximum T-Bill Limit", Arrays.asList(0.0, 1.0, 0.0), "<=", 500.0),
                        new LpConstraint("Maximum Repo Limit", Arrays.asList(0.0, 0.0, 1.0), "<=", 400.0),
                        new LpConstraint("Combined Cash & Repo Min", Arrays.asList(1.0, 0.0, 1.0), ">=", 400.0)),
                true);

        // MODEL 4 — SIMPLE EDUCATIONAL MODEL
        SimplexDemoModelDocument m4 = new SimplexDemoModelDocument(
                "Classic LP Demo",
                "MAXIMIZE",
                Arrays.asList(
                        new LpVariable("ProductA", 40.0, "Unit profit of Product A", 0.0, 100.0),
                        new LpVariable("ProductB", 30.0, "Unit profit of Product B", 0.0, 100.0)),
                Arrays.asList(
                        new LpConstraint("Machine Hours Limit", Arrays.asList(2.0, 1.0), "<=", 40.0),
                        new LpConstraint("Labor Hours Limit", Arrays.asList(1.0, 2.0), "<=", 50.0)),
                true);

        repository.saveAll(Arrays.asList(m1, m2, m3, m4));
    }
}
