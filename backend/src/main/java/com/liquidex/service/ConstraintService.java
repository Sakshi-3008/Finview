package com.liquidex.service;

import com.liquidex.dto.ConstraintDto;
import com.liquidex.exception.DuplicateResourceException;
import com.liquidex.exception.ResourceNotFoundException;
import com.liquidex.model.ConstraintDocument;
import com.liquidex.repository.ConstraintRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConstraintService {

    private final ConstraintRepository constraintRepository;

    public ConstraintService(ConstraintRepository constraintRepository) {
        this.constraintRepository = constraintRepository;
    }

    public List<ConstraintDto> getAllConstraints() {
        return getAllConstraintDocuments().stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<ConstraintDocument> getAllConstraintDocuments() {
        List<ConstraintDocument> docs;
        try {
            docs = constraintRepository.findAll();
            if (docs.isEmpty()) {
                docs = seedDefaultConstraints();
            }
        } catch (Exception e) {
            docs = seedDefaultConstraints();
        }
        return docs.stream()
                .filter(c -> com.finview.platform.security.BankContext.matchesCurrentBank(c.getBankId()))
                .collect(Collectors.toList());
    }

    public ConstraintDto createConstraint(ConstraintDto dto) {
        if (constraintRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("Constraint code already exists: " + dto.getCode());
        }
        ConstraintDocument doc = toDocument(dto);
        doc.setBankId(com.finview.platform.security.BankContext.resolveBankIdOrDefault("BANK-A"));
        ConstraintDocument saved = constraintRepository.save(doc);
        return toDto(saved);
    }

    public ConstraintDto updateConstraint(String code, ConstraintDto dto) {
        ConstraintDocument doc = constraintRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Constraint not found: " + code));
        com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(doc.getBankId(), "constraint");

        if (dto.getName() != null) doc.setName(dto.getName());
        if (dto.getType() != null) doc.setType(dto.getType());
        if (dto.getVariable() != null) doc.setVariable(dto.getVariable());
        if (dto.getOperator() != null) doc.setOperator(dto.getOperator());
        if (dto.getLimit() != null) doc.setLimit(dto.getLimit());
        if (dto.getUnit() != null) doc.setUnit(dto.getUnit());
        if (dto.getSeverity() != null) doc.setSeverity(dto.getSeverity());
        if (dto.getEnabled() != null) doc.setEnabled(dto.getEnabled());

        ConstraintDocument updated = constraintRepository.save(doc);
        return toDto(updated);
    }

    public void deleteConstraint(String code) {
        ConstraintDocument doc = constraintRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Constraint not found: " + code));
        com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(doc.getBankId(), "constraint");
        constraintRepository.deleteByCode(code);
    }

    private ConstraintDto toDto(ConstraintDocument doc) {
        return new ConstraintDto(
                doc.getId(),
                doc.getCode(),
                doc.getName(),
                doc.getType(),
                doc.getVariable(),
                doc.getOperator(),
                doc.getLimit(),
                doc.getUnit(),
                doc.getSeverity(),
                doc.isEnabled()
        );
    }

    private ConstraintDocument toDocument(ConstraintDto dto) {
        return new ConstraintDocument(
                dto.getId(),
                dto.getCode(),
                dto.getName(),
                dto.getType(),
                dto.getVariable(),
                dto.getOperator(),
                dto.getLimit(),
                dto.getUnit(),
                dto.getSeverity(),
                dto.getEnabled() != null ? dto.getEnabled() : true
        );
    }

    private List<ConstraintDocument> seedDefaultConstraints() {
        List<ConstraintDocument> defaults = Arrays.asList(
                new ConstraintDocument(null, "C002", "Minimum Mumbai Buffer", "BRANCH_BUFFER", "mumbaiLiquidity", ">=", 1800.0, "Cr", "HIGH", true),
                new ConstraintDocument(null, "C003", "Minimum Delhi Buffer", "BRANCH_BUFFER", "delhiLiquidity", ">=", 1400.0, "Cr", "HIGH", true),
                new ConstraintDocument(null, "C004", "Minimum Pune Buffer", "BRANCH_BUFFER", "puneLiquidity", ">=", 900.0, "Cr", "MEDIUM", true),
                new ConstraintDocument(null, "C005", "Minimum Bengaluru Buffer", "BRANCH_BUFFER", "bengaluruLiquidity", ">=", 1200.0, "Cr", "MEDIUM", true),
                new ConstraintDocument(null, "C006", "Minimum Chennai Buffer", "BRANCH_BUFFER", "chennaiLiquidity", ">=", 1050.0, "Cr", "HIGH", true),
                new ConstraintDocument(null, "C007", "Maximum Internal Transfer", "TRANSFER", "internalTransfer", "<=", 500.0, "Cr", "MEDIUM", true),
                new ConstraintDocument(null, "C008", "Maximum T-Bill Allocation", "INVESTMENT", "tbillAllocation", "<=", 1000.0, "Cr", "MEDIUM", true),
                new ConstraintDocument(null, "C009", "Minimum Cash Holding", "LIQUIDITY", "cashHolding", ">=", 2500.0, "Cr", "CRITICAL", true),
                new ConstraintDocument(null, "C010", "Maximum Borrowing", "FUNDING", "borrowing", "<=", 1200.0, "Cr", "HIGH", true),
                new ConstraintDocument(null, "C011", "Maximum USD Exposure", "FX", "usdExposure", "<=", 1200.0, "Cr", "MEDIUM", true),
                new ConstraintDocument(null, "C012", "Maximum EUR Exposure", "FX", "eurExposure", "<=", 600.0, "Cr", "LOW", true),
                new ConstraintDocument(null, "C013", "Maximum Counterparty Exposure", "RISK", "counterpartyExposure", "<=", 750.0, "Cr", "HIGH", true),
                new ConstraintDocument(null, "C014", "Minimum High Quality Liquid Assets", "REGULATORY_SIMULATION", "hqlA", ">=", 3500.0, "Cr", "CRITICAL", true),
                new ConstraintDocument(null, "C015", "Maximum Maturity Gap", "MATURITY", "maturityGap", "<=", 900.0, "Cr", "HIGH", true),
                new ConstraintDocument(null, "C016", "Minimum Stress Coverage", "STRESS", "stressCoverage", ">=", 1.2, "ratio", "CRITICAL", true),
                new ConstraintDocument(null, "C017", "Maximum Repo Cost", "FUNDING", "repoCost", "<=", 7.5, "percent", "MEDIUM", true),
                new ConstraintDocument(null, "C018", "Maximum Daily Outflow", "CASH_FLOW", "dailyOutflow", "<=", 1800.0, "Cr", "HIGH", true),
                new ConstraintDocument(null, "C019", "Minimum Forecast Confidence", "FORECAST", "forecastConfidence", ">=", 0.75, "ratio", "MEDIUM", true),
                new ConstraintDocument(null, "C020", "Maximum Idle Cash", "LIQUIDITY", "idleCash", "<=", 900.0, "Cr", "LOW", true)
        );
        try {
            return constraintRepository.saveAll(defaults);
        } catch (Exception e) {
            // In case MongoDB is offline or in fallback mode
            return defaults;
        }
    }
}
