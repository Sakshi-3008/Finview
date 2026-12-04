package com.liquidex.service;

import com.liquidex.dto.BranchLiquidityDto;
import com.liquidex.dto.LiquiditySummaryDto;
import com.liquidex.dto.OptimizationResultDto;
import com.liquidex.dto.ScenarioDto;
import com.liquidex.model.BranchDocument;
import com.liquidex.model.ConstraintDocument;
import com.liquidex.optimization.OptimizationService;
import com.liquidex.repository.BranchRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LiquidityService {

    private final ConstraintService constraintService;
    private final OptimizationService optimizationService;
    private final BranchRepository branchRepository;

    public LiquidityService(ConstraintService constraintService,
                            OptimizationService optimizationService,
                            BranchRepository branchRepository) {
        this.constraintService = constraintService;
        this.optimizationService = optimizationService;
        this.branchRepository = branchRepository;
    }

    @PostConstruct
    public void seedBranchesIfEmpty() {
        if (branchRepository.count() == 0) {
            List<BranchDocument> defaultBranches = Arrays.asList(
                    new BranchDocument(null, "Mumbai", 4120.0, 1800.0),
                    new BranchDocument(null, "Delhi", 1150.0, 1400.0),
                    new BranchDocument(null, "Pune", 1240.0, 900.0),
                    new BranchDocument(null, "Bengaluru", 1980.0, 1200.0),
                    new BranchDocument(null, "Chennai", 1010.0, 1050.0)
            );
            branchRepository.saveAll(defaultBranches);
        }
    }

    public LiquiditySummaryDto getSummary() {
        List<BranchDocument> branches = getAllBranchDocuments();

        double totalCash = branches.stream().mapToDouble(b -> b.getCash() != null ? b.getCash() : 0.0).sum();
        double totalMinimumLiquidity = branches.stream().mapToDouble(b -> b.getMinimum() != null ? b.getMinimum() : 0.0).sum();
        double projectedSurplus = totalCash - totalMinimumLiquidity;

        List<ConstraintDocument> constraints = constraintService.getAllConstraintDocuments();
        OptimizationResultDto opt = optimizationService.runOptimization(constraints, new ScenarioDto());

        int activeConstraints = constraints.size();
        int breaches = (int) branches.stream().filter(b -> b.getCash() < b.getMinimum()).count();

        return new LiquiditySummaryDto(
                totalCash,
                totalMinimumLiquidity,
                projectedSurplus,
                activeConstraints,
                breaches,
                3
        );
    }

    public List<BranchLiquidityDto> getBranches() {
        List<BranchDocument> docs = getAllBranchDocuments();

        return docs.stream()
                .map(d -> new BranchLiquidityDto(d.getName(), d.getCash(), d.getMinimum()))
                .collect(Collectors.toList());
    }

    public List<BranchDocument> getAllBranchDocuments() {
        if (branchRepository.count() == 0) {
            seedBranchesIfEmpty();
        }
        return branchRepository.findAll().stream()
                .filter(b -> com.finview.platform.security.BankContext.matchesCurrentBank(b.getBankId()))
                .collect(Collectors.toList());
    }

    public BranchDocument createBranch(BranchDocument doc) {
        if (doc.getName() == null || doc.getName().isBlank()) {
            throw new IllegalArgumentException("Branch name is required.");
        }
        doc.setBankId(com.finview.platform.security.BankContext.resolveBankIdOrDefault("BANK-A"));
        return branchRepository.save(doc);
    }

    public BranchDocument updateBranch(String id, BranchDocument doc) {
        BranchDocument existing = branchRepository.findById(id)
                .orElseThrow(() -> new com.liquidex.exception.ResourceNotFoundException("Branch not found: " + id));
        com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(existing.getBankId(), "branch");
        doc.setId(id);
        doc.setBankId(existing.getBankId() != null ? existing.getBankId() : com.finview.platform.security.BankContext.resolveBankIdOrDefault("BANK-A"));
        return branchRepository.save(doc);
    }

    public void deleteBranch(String id) {
        BranchDocument existing = branchRepository.findById(id)
                .orElseThrow(() -> new com.liquidex.exception.ResourceNotFoundException("Branch not found: " + id));
        com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(existing.getBankId(), "branch");
        branchRepository.deleteById(id);
    }
}
