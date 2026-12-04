package com.liquidex.service;

import com.liquidex.dto.DecisionHistoryDto;
import com.liquidex.dto.OptimizationResultDto;
import com.liquidex.model.DecisionHistoryDocument;
import com.liquidex.repository.DecisionHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DecisionHistoryService {

    private final DecisionHistoryRepository decisionHistoryRepository;
    private final List<DecisionHistoryDto> inMemoryHistory = new ArrayList<>();

    public DecisionHistoryService(DecisionHistoryRepository decisionHistoryRepository) {
        this.decisionHistoryRepository = decisionHistoryRepository;
    }

    public void recordDecision(OptimizationResultDto optResult) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("M/d/yyyy, h:mm:ss a"));
        String mode = optResult.getMode() != null ? optResult.getMode() : "LOCAL_DEMO";
        int transfersCount = optResult.getRecommendations() != null ? optResult.getRecommendations().size() : 0;
        double cost = optResult.getTotalTransferCost() != null ? optResult.getTotalTransferCost() : 0.0;
        
        String scenarioDesc = "Normal Operation";
        if (optResult.getScenario() != null) {
            scenarioDesc = String.format("Shock: %.1f, Funding Δ: %.1f%%, FX: %.1f",
                    optResult.getScenario().getWithdrawalShock(),
                    optResult.getScenario().getFundingCostChange(),
                    optResult.getScenario().getFxShock());
        }

        DecisionHistoryDto dto = new DecisionHistoryDto(null, timestamp, mode, transfersCount, cost, scenarioDesc);

        try {
            DecisionHistoryDocument doc = new DecisionHistoryDocument(null, timestamp, mode, transfersCount, cost, scenarioDesc);
            doc.setBankId(com.finview.platform.security.BankContext.resolveBankIdOrDefault("BANK-A"));
            DecisionHistoryDocument saved = decisionHistoryRepository.save(doc);
            dto.setId(saved.getId());
        } catch (Exception e) {
            // Fallback in memory
            inMemoryHistory.add(0, dto);
        }
    }

    public List<DecisionHistoryDto> getHistory() {
        try {
            List<DecisionHistoryDocument> docs = decisionHistoryRepository.findAll().stream()
                    .filter(d -> com.finview.platform.security.BankContext.matchesCurrentBank(d.getBankId()))
                    .sorted(java.util.Comparator.comparing(DecisionHistoryDocument::getId, java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
                    .limit(20)
                    .toList();
            if (!docs.isEmpty()) {
                return docs.stream()
                        .map(d -> new DecisionHistoryDto(d.getId(), d.getTimestamp(), d.getMode(), d.getTransfersCount(), d.getTotalTransferCost(), d.getScenarioDescription()))
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            // MongoDB unreadable, return memory list
        }
        return inMemoryHistory;
    }
}
