package com.fdi.banking.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.*;
import com.fdi.banking.model.Enums.*;
import java.util.List;

public final class Requests {
    private Requests() {}

    public record LoginRequest(
        @NotBlank(message = "User ID is required") String userId,
        @NotNull(message = "Role is required") Role role,
        @NotBlank(message = "Password is required") String password
    ) {}

    public record RegisterCustomerRequest(
        @JsonAlias({"userId", "customerId"})
        @NotBlank(message = "Customer ID is required")
        @Size(max = 50, message = "Customer ID must not exceed 50 characters")
        String customerId,

        @NotBlank(message = "Full name is required")
        @Size(max = 120, message = "Full name must not exceed 120 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 180, message = "Email must not exceed 180 characters")
        String email,

        @JsonAlias({"contactNumber", "contact"})
        @NotBlank(message = "Contact number is required")
        @Size(max = 30, message = "Contact number must not exceed 30 characters")
        String contact,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
        String password,

        @NotBlank(message = "Confirm password is required")
        @Size(min = 8, max = 100, message = "Confirm password must be at least 8 characters")
        String confirmPassword
    ) {
        public String userId() {
            return customerId;
        }
    }

    public record RegisterManagerRequest(
        @JsonAlias({"userId", "managerId"})
        @NotBlank(message = "Manager ID is required")
        @Size(max = 50, message = "Manager ID must not exceed 50 characters")
        String managerId,

        @NotBlank(message = "Full name is required")
        @Size(max = 120, message = "Full name must not exceed 120 characters")
        String fullName,

        @Email(message = "Email must be a valid email address")
        @Size(max = 180, message = "Email must not exceed 180 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
        String password,

        @NotBlank(message = "Confirm password is required")
        @Size(min = 8, max = 100, message = "Confirm password must be at least 8 characters")
        String confirmPassword
    ) {
        public String userId() {
            return managerId;
        }
    }


    public record SimulationRequest(
        @NotNull ScenarioType scenarioType,
        Double incomeChangePercent,
        Double expenseChange,
        Double interestRate,
        Double emi,
        Integer tenure,
        Double newObligation,
        String name,
        String changeDescription,
        Double simulatedIncome,
        Double simulatedExpenses
    ) {
        public SimulationRequest(
            ScenarioType scenarioType,
            Double incomeChangePercent,
            Double expenseChange,
            Double interestRate,
            Double emi,
            Integer tenure,
            Double newObligation,
            String name,
            String changeDescription
        ) {
            this(scenarioType, incomeChangePercent, expenseChange, interestRate, emi, tenure, newObligation, name, changeDescription, null, null);
        }
    }

    public record NegotiationCreateRequest(
        @NotBlank String customerId,
        @NotBlank String loanAccount,
        @NotBlank String reason,
        @NotBlank String customerMessage,
        @NotBlank String requestedSupport,
        String twinSnapshotId,
        String scenarioId
    ) {}

    public record MessageRequest(
        @NotBlank String senderId,
        @NotNull Role senderRole,
        @NotBlank String message,
        String proposalId
    ) {}

    public record ProposalRequest(
        @NotBlank String planName,
        @Positive double emi,
        @Positive int tenure,
        double estimatedTotalRepayment,
        @NotBlank String estimatedStress,
        @NotBlank String estimatedRisk,
        @NotBlank String expectedRecovery,
        @NotBlank String policyConstraintStatus,
        String creditManagerMessage,
        String createdBy
    ) {}

    public record RespondRequest(
        @NotNull NegotiationStatus action,
        String message
    ) {}

    public record ModificationRequest(
        @NotBlank String requestedChange,
        @NotBlank String message
    ) {}

    public record OnboardingRequest(
        @NotBlank String customerId,
        String fullName,
        String email,
        String contact,
        String dob,
        String employmentType,
        String occupation,
        String city,

        @Min(value = 0, message = "Primary monthly income cannot be negative") double primaryMonthlyIncome,
        @Min(value = 0, message = "Other monthly income cannot be negative") double otherMonthlyIncome,
        String incomeFrequency,
        String incomeStability,

        @Min(value = 0, message = "Rent expenses cannot be negative") double rentExpenses,
        @Min(value = 0, message = "Food expenses cannot be negative") double foodExpenses,
        @Min(value = 0, message = "Utilities expenses cannot be negative") double utilitiesExpenses,
        @Min(value = 0, message = "Transport expenses cannot be negative") double transportExpenses,
        @Min(value = 0, message = "Healthcare expenses cannot be negative") double healthcareExpenses,
        @Min(value = 0, message = "Education expenses cannot be negative") double educationExpenses,
        @Min(value = 0, message = "Entertainment expenses cannot be negative") double entertainmentExpenses,
        @Min(value = 0, message = "Other expenses cannot be negative") double otherExpenses,

        boolean hasExistingLoans,
        List<LoanItem> loansList,

        @Min(value = 0, message = "Family support obligation cannot be negative") double familySupportObligation,
        @Min(value = 0, message = "Insurance obligation cannot be negative") double insuranceObligation,
        @Min(value = 0, message = "Education obligation cannot be negative") double educationObligation,
        @Min(value = 0, message = "Other obligations cannot be negative") double otherObligationsBreakdown,

        @Min(value = 0, message = "Available balance cannot be negative") double availableBalance,
        @Min(value = 0, message = "Savings cannot be negative") double savings,
        @Min(value = 0, message = "Emergency fund cannot be negative") double emergencyFund,
        @Min(value = 0, message = "Investments cannot be negative") double investments,

        List<GoalItem> goalsList
    ) {
        public record LoanItem(
            String loanType,
            @Min(value = 0, message = "Outstanding principal cannot be negative") double outstandingPrincipal,
            @Min(value = 0, message = "Interest rate cannot be negative") @Max(value = 100, message = "Interest rate cannot exceed 100%") double interestRate,
            @Min(value = 0, message = "Monthly EMI cannot be negative") double monthlyEmi,
            @Min(value = 1, message = "Remaining tenure must be at least 1 month") int remainingTenure
        ) {}

        public record GoalItem(
            String goalType,
            @Min(value = 0, message = "Target amount cannot be negative") double targetAmount,
            String targetDate,
            @Min(value = 0, message = "Monthly contribution cannot be negative") double monthlyContribution
        ) {}
    }
}
