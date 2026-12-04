package bank_decision_engine_backend.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import bank_decision_engine_backend.model.SettlementOption;

@Service
public class SettlementService {

    public List<SettlementOption> getSettlementOptions() {

        return List.of(

                new SettlementOption(
                        "Same Day",
                        "Fastest settlement",
                        new BigDecimal("750"),
                        "INR",
                        0
                ),

                new SettlementOption(
                        "1 Day",
                        "Standard settlement",
                        new BigDecimal("480"),
                        "INR",
                        1
                ),

                new SettlementOption(
                        "2 Days",
                        "Economical settlement",
                        new BigDecimal("300"),
                        "INR",
                        2
                )

        );
    }


    public SettlementOption getSettlement(
            String settlement
    ) {

        return getSettlementOptions()
                .stream()
                .filter(option ->
                        option.settlement()
                                .equalsIgnoreCase(settlement)
                )
                .findFirst()
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Invalid settlement option"
                        )
                );
    }
}