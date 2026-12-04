package com.intentsecurity.service;

import com.intentsecurity.dto.ContextIndicators;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Simple keyword‑based NLP context extraction service.
 * Scans free‑text input for predefined manipulation indicators.
 * This implementation is deliberately lightweight and does not perform any risk scoring.
 */
@Component
public class ContextExtractionService {

    // Map of keyword -> setter consumer for ContextIndicators
    private static final Map<String, Consumer<ContextIndicators>> KEYWORD_MAP = new HashMap<>();

    static {
        // Example keyword mappings – can be extended as needed
        KEYWORD_MAP.put("authority impersonation", ctx -> ctx.setAuthorityImpersonation(Boolean.TRUE));
        KEYWORD_MAP.put("safe account", ctx -> ctx.setSafeAccount(Boolean.TRUE));
        KEYWORD_MAP.put("urgency", ctx -> ctx.setUrgency(Boolean.TRUE));
        KEYWORD_MAP.put("external instruction", ctx -> ctx.setExternalInstruction(Boolean.TRUE));
        KEYWORD_MAP.put("investment promise", ctx -> ctx.setInvestmentPromise(Boolean.TRUE));
        // Add more keyword mappings here
    }

    /**
     * Extracts context indicators from the provided free‑text.
     *
     * @param text free‑form user note or message
     * @return {@link ContextIndicators} containing the detected flags
     */
    public ContextIndicators extractContext(String text) {
        if (text == null || text.isBlank()) {
            return new ContextIndicators();
        }
        String lower = text.toLowerCase();
        ContextIndicators indicators = new ContextIndicators();
        for (Map.Entry<String, Consumer<ContextIndicators>> entry : KEYWORD_MAP.entrySet()) {
            if (lower.contains(entry.getKey())) {
                entry.getValue().accept(indicators);
            }
        }
        return indicators;
    }
}
