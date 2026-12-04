package com.liquidex.optimization;

import com.liquidex.dto.EvaluatedConstraintDto;
import com.liquidex.dto.OptimizationResultDto;
import com.liquidex.dto.ScenarioDto;
import com.liquidex.dto.TransferRecommendationDto;
import com.liquidex.model.ConstraintDocument;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LocalDemoOptimizationServiceImpl implements OptimizationService {

    private static class BranchState {
        String name;
        double cash;
        double minimum;
        double surplus;

        BranchState(String name, double cash, double minimum) {
            this.name = name;
            this.cash = cash;
            this.minimum = minimum;
            this.surplus = cash - minimum;
        }
    }

    @Override
    public OptimizationResultDto runOptimization(List<ConstraintDocument> constraints, ScenarioDto scenario) {
        if (scenario == null) {
            scenario = new ScenarioDto();
        }

        double shock = scenario.getWithdrawalShock();
        double fundingCostChange = scenario.getFundingCostChange();
        double fxShock = scenario.getFxShock();

        List<BranchState> branches = Arrays.asList(
                new BranchState("Mumbai", 4120.0, 1800.0),
                new BranchState("Delhi", 1150.0, 1400.0),
                new BranchState("Pune", 1240.0, 900.0),
                new BranchState("Bengaluru", 1980.0, 1200.0),
                new BranchState("Chennai", 1010.0, 1050.0)
        );

        for (BranchState branch : branches) {
            branch.cash = Math.max(0.0, branch.cash - shock * 0.2);
            branch.surplus = branch.cash - branch.minimum;
        }

        List<TransferRecommendationDto> recommendations = new ArrayList<>();
        double totalCost = 0.0;

        List<BranchState> donors = branches.stream()
                .filter(b -> b.surplus > 0)
                .sorted((a, b) -> Double.compare(b.surplus, a.surplus))
                .collect(Collectors.toList());

        List<BranchState> receivers = branches.stream()
                .filter(b -> b.surplus < 0)
                .sorted((a, b) -> Double.compare(a.surplus, b.surplus))
                .collect(Collectors.toList());

        for (BranchState receiver : receivers) {
            double deficit = Math.abs(receiver.surplus);

            for (BranchState donor : donors) {
                if (deficit <= 0 || donor.surplus <= 0) break;

                double amount = Math.min(deficit, Math.min(donor.surplus, 500.0));
                if (amount <= 0) continue;

                double cost = (amount / 100.0) * (0.10 + fundingCostChange / 100.0);
                
                recommendations.add(new TransferRecommendationDto(
                        donor.name,
                        receiver.name,
                        round(amount),
                        round(cost),
                        receiver.name + " needs liquidity coverage"
                ));

                donor.surplus -= amount;
                deficit -= amount;
                totalCost += cost;
            }
        }

        double totalLiquidity = branches.stream().mapToDouble(b -> b.cash).sum();
        double internalTransferSum = recommendations.stream().mapToDouble(TransferRecommendationDto::getAmount).sum();

        Map<String, Double> sampleValues = new HashMap<>();
        sampleValues.put("totalLiquidity", round(totalLiquidity));
        sampleValues.put("mumbaiLiquidity", round(branches.get(0).cash));
        sampleValues.put("delhiLiquidity", round(branches.get(1).cash));
        sampleValues.put("puneLiquidity", round(branches.get(2).cash));
        sampleValues.put("bengaluruLiquidity", round(branches.get(3).cash));
        sampleValues.put("chennaiLiquidity", round(branches.get(4).cash));
        sampleValues.put("internalTransfer", round(internalTransferSum));
        sampleValues.put("tbillAllocation", 320.0);
        sampleValues.put("cashHolding", round(4200.0 - shock));
        sampleValues.put("borrowing", 0.0);
        sampleValues.put("usdExposure", round(980.0 + fxShock));
        sampleValues.put("eurExposure", 410.0);
        sampleValues.put("counterpartyExposure", 620.0);
        sampleValues.put("hqlA", round(3900.0 - shock));
        sampleValues.put("maturityGap", 640.0);
        sampleValues.put("stressCoverage", round(1.35 - shock / 10000.0));
        sampleValues.put("repoCost", round(6.8 + fundingCostChange));
        sampleValues.put("dailyOutflow", round(1420.0 + shock));
        sampleValues.put("forecastConfidence", 0.86);
        sampleValues.put("idleCash", 620.0);

        List<EvaluatedConstraintDto> evaluatedConstraints = new ArrayList<>();
        if (constraints != null) {
            for (ConstraintDocument c : constraints) {
                if (!c.isEnabled()) continue;
                double val = sampleValues.getOrDefault(c.getVariable(), 0.0);
                boolean pass = false;
                if (">=".equals(c.getOperator())) {
                    pass = val >= c.getLimit();
                } else if ("<=".equals(c.getOperator())) {
                    pass = val <= c.getLimit();
                }

                evaluatedConstraints.add(new EvaluatedConstraintDto(
                        c.getId(),
                        c.getCode(),
                        c.getName(),
                        c.getType(),
                        c.getVariable(),
                        c.getOperator(),
                        c.getLimit(),
                        c.getUnit(),
                        c.getSeverity(),
                        c.isEnabled(),
                        val,
                        pass ? "PASS" : "BREACH"
                ));
            }
        }

        return new OptimizationResultDto(
                true,
                "LOCAL_DEMO",
                Instant.now().toString(),
                scenario,
                recommendations,
                round(totalCost),
                evaluatedConstraints,
                sampleValues
        );
    }

    private double round(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
