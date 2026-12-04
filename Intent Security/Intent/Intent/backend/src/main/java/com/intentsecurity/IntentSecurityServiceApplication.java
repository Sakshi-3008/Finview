package com.intentsecurity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.intentsecurity.config.RiskConfig;
import com.intentsecurity.config.InterventionConfig;

/**
 * Intent Security Service — Spring Boot entry point.
 *
 * <p>This service is a B2B pre-payment fraud and Authorised Push Payment
 * (APP) scam detection engine.  It provides:
 * <ul>
 *   <li>Real-time intent risk scoring for in-flight payment transactions.</li>
 *   <li>Targeted, evidence-driven intervention question selection.</li>
 *   <li>Sequential risk update on customer response.</li>
 *   <li>Ground-truth outcome recording for downstream ML retraining.</li>
 * </ul>
 *
 * <p><strong>Privacy invariant:</strong> This service NEVER processes, stores,
 * or transmits authentication secrets (passwords, PINs, OTPs, CVVs, raw
 * keystrokes).  Only pseudonymous IDs and non-secret financial metadata
 * are permitted.
 */
@SpringBootApplication
@EnableConfigurationProperties({ RiskConfig.class, InterventionConfig.class })
public class IntentSecurityServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntentSecurityServiceApplication.class, args);
    }
}
