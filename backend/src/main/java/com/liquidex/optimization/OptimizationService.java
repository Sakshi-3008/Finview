package com.liquidex.optimization;

import com.liquidex.dto.OptimizationResultDto;
import com.liquidex.dto.ScenarioDto;
import com.liquidex.model.ConstraintDocument;

import java.util.List;

public interface OptimizationService {
    /**
     * Executes liquidity optimization based on enabled constraints and scenario shocks.
     * Isolated interface for easy replacement with Python + HiGHS, OR-Tools, or external solvers.
     */
    OptimizationResultDto runOptimization(List<ConstraintDocument> constraints, ScenarioDto scenario);
}
