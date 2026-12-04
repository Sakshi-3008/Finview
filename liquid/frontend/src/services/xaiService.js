import api from './api';

/**
 * XAI Service Abstraction for Optimization Rationale.
 * Will connect to the XAI API endpoint once configured.
 */
export const fetchOptimizationExplanation = async (solution, model) => {
  if (!solution) return null;

  // Placeholder for future XAI API call:
  // const response = await api.post('/xai/explain', { solution, model });
  // return response.data;

  // Local deterministic calculation for XAI readiness:
  const allocations = solution.variableAllocations || {};
  const binding = solution.bindingConstraints || [];
  const nonBinding = solution.nonBindingConstraints || [];
  const utilizations = solution.constraintUtilizations || [];

  const mainBinding = binding.length > 0 ? binding.join(', ') : 'None';
  const slackItems = utilizations.filter((u) => u.slack > 0);

  return {
    objectiveValue: solution.objectiveValue,
    iterations: solution.totalIterations,
    bindingConstraints: binding,
    nonBindingConstraints: nonBinding,
    allocations,
    slackItems,
    summaryRationale: binding.length > 0
      ? `The allocation is constrained by ${mainBinding}. Increasing the limits on these binding constraints will allow the optimizer to allocate higher amounts to higher-yielding assets.`
      : 'All policy requirements are satisfied with available slack capacity across the portfolio.',
  };
};
