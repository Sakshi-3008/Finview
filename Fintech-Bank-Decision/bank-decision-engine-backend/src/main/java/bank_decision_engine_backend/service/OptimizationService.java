package bank_decision_engine_backend.service;

import bank_decision_engine_backend.model.OptimizationResponse;
import bank_decision_engine_backend.model.PaymentRequest;
import bank_decision_engine_backend.model.PaymentRoute;

import java.util.List;

/**
 * Standard optimization service contract for payment routing engines.
 */
public interface OptimizationService {
    OptimizationResponse optimize(PaymentRequest request, List<PaymentRoute> candidateRoutes);
}
