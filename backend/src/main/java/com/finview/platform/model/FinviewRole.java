package com.finview.platform.model;

public enum FinviewRole {
    ADMIN("Admin"),
    FRAUD_ANALYST("Fraud Analyst"),
    TREASURY_OFFICER("Treasury Officer"),
    FINANCIAL_ANALYST("Financial Analyst"),
    PAYMENT_FX_OFFICER("Payment / FX Officer"),
    MANAGER("Manager"),
    AUDITOR("Auditor"),
    CUSTOMER("Customer");

    private final String label;

    FinviewRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static FinviewRole fromInput(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Role is required");
        }
        String normalized = value.trim().toUpperCase()
                .replace(" / ", "_")
                .replace("/", "_")
                .replace(" ", "_");
        for (FinviewRole r : values()) {
            if (r.name().equals(normalized)
                    || r.label.equalsIgnoreCase(value.trim())) {
                return r;
            }
        }
        throw new IllegalArgumentException("Unsupported role: " + value);
    }

    public boolean isAdmin() {
        return this == ADMIN;
    }
}

