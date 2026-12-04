package bank_decision_engine_backend.service;

import bank_decision_engine_backend.model.MarketResponse;
import bank_decision_engine_backend.model.OptimizationResponse;
import bank_decision_engine_backend.model.PaymentRequest;
import org.springframework.stereotype.Service;

@Service
public class PaymentOptimizationService {

    private final CrossBorderPaymentService crossBorderPaymentService;

    public PaymentOptimizationService(CrossBorderPaymentService crossBorderPaymentService) {
        this.crossBorderPaymentService = crossBorderPaymentService;
    }

    public OptimizationResponse optimize(PaymentRequest request) {
        return crossBorderPaymentService.optimize(request);
    }

    public MarketResponse getMarketData() {
        return crossBorderPaymentService.getMarketData();
    }
}