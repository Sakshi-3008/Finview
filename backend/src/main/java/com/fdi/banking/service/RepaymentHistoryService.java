package com.fdi.banking.service;

import com.fdi.banking.dto.RepaymentHistoryDTO.*;
import com.fdi.banking.model.NegotiationRequest;
import com.fdi.banking.model.RepaymentHistory;
import com.fdi.banking.repository.NegotiationRequestRepository;
import com.fdi.banking.repository.RepaymentHistoryRepository;
import com.fdi.banking.security.UserPrincipal;
import com.finview.platform.security.BankContext;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

@Service
public class RepaymentHistoryService {

    private static final Pattern LOAN_ACCOUNT_PATTERN = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9\\-_]{2,49}$");

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "PAID", "PARTIAL", "OVERDUE", "PENDING", "DEFAULTED", "MISSED");

    private static final Set<String> ALLOWED_SOURCES = Set.of(
            "IMPORTED_LEDGER");

    private final RepaymentHistoryRepository repaymentHistoryRepository;
    private final NegotiationRequestRepository negotiationRequestRepository;

    public RepaymentHistoryService(
            RepaymentHistoryRepository repaymentHistoryRepository,
            NegotiationRequestRepository negotiationRequestRepository) {
        this.repaymentHistoryRepository = repaymentHistoryRepository;
        this.negotiationRequestRepository = negotiationRequestRepository;
    }

    public RepaymentHistoryPageResponse getRepaymentHistoryForCustomer(
            String customerId,
            UserPrincipal principal,
            Integer page,
            Integer size,
            String loanAccount,
            String status,
            String source) {

        if (principal == null || !principal.isCustomer() || !Objects.equals(principal.getCustomerId(), customerId)) {
            throw new AccessDeniedException("Access denied: You can only view your own repayment history");
        }

        return fetchPaginatedHistory(customerId, page, size, loanAccount, status, source);
    }

    public RepaymentHistoryPageResponse getRepaymentHistoryForManager(
            String negotiationCaseId,
            UserPrincipal principal,
            Integer page,
            Integer size,
            String loanAccount,
            String status,
            String source) {

        if (principal == null || !principal.isCreditManager()) {
            throw new AccessDeniedException(
                    "Access denied: Only credit managers can view repayment history for negotiation cases");
        }

        NegotiationRequest request = negotiationRequestRepository.findByRequestId(negotiationCaseId)
                .or(() -> negotiationRequestRepository.findById(negotiationCaseId))
                .orElseThrow(() -> new NoSuchElementException("Negotiation case not found: " + negotiationCaseId));

        BankContext.assertResourceBelongsToCurrentBank(request.getBankId(), "negotiation case");
        String customerId = request.getCustomerId();

        return fetchPaginatedHistory(customerId, page, size, loanAccount, status, source);
    }

    private RepaymentHistoryPageResponse fetchPaginatedHistory(
            String customerId,
            Integer page,
            Integer size,
            String loanAccount,
            String status,
            String source) {

        int resolvedPage = page != null ? page : 0;
        int resolvedSize = size != null ? size : 20;

        if (resolvedPage < 0) {
            throw new IllegalArgumentException("Page index must not be negative");
        }
        if (resolvedSize < 1 || resolvedSize > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        String validatedLoanAccount = null;
        if (loanAccount != null) {
            String trimmed = loanAccount.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Loan account filter must not be blank");
            }
            if (!LOAN_ACCOUNT_PATTERN.matcher(trimmed).matches()) {
                throw new IllegalArgumentException("Invalid loan account format: " + loanAccount);
            }
            validatedLoanAccount = trimmed;
        }

        String normalizedStatus = null;
        if (status != null) {
            if (status.isBlank()) {
                throw new IllegalArgumentException("Payment status filter must not be blank");
            }
            normalizedStatus = status.trim().toUpperCase();
            if (!ALLOWED_STATUSES.contains(normalizedStatus)) {
                throw new IllegalArgumentException("Invalid payment status filter: " + status);
            }
        }

        String normalizedSource = null;
        if (source != null) {
            if (source.isBlank()) {
                throw new IllegalArgumentException("Record source filter must not be blank");
            }
            normalizedSource = source.trim().toUpperCase();
            if (!ALLOWED_SOURCES.contains(normalizedSource)) {
                throw new IllegalArgumentException("Invalid record source filter: " + source);
            }
        }

        final String finalLoanAccount = validatedLoanAccount;
        final String finalStatus = normalizedStatus;
        final String finalSource = normalizedSource;

        List<RepaymentHistory> all = repaymentHistoryRepository.findByCustomerIdOrderByRecordedAtDesc(customerId);
        List<RepaymentHistory> filtered = all.stream()
                .filter(rh -> BankContext.matchesCurrentBank(rh.getBankId()))
                .filter(rh -> finalLoanAccount == null || Objects.equals(rh.getLoanAccount(), finalLoanAccount))
                .filter(rh -> finalStatus == null || (rh.getStatus() != null && rh.getStatus().equalsIgnoreCase(finalStatus)))
                .filter(rh -> {
                    if (finalSource == null) return true;
                    if ("IMPORTED_LEDGER".equals(finalSource)) {
                        return rh.getSource() == null || rh.getSource().isEmpty() || "IMPORTED_LEDGER".equals(rh.getSource());
                    }
                    return Objects.equals(rh.getSource(), finalSource);
                })
                .sorted(Comparator.comparing(RepaymentHistory::getRecordedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(RepaymentHistory::getId, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        long totalElements = filtered.size();
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / resolvedSize);
        int fromIndex = Math.min(resolvedPage * resolvedSize, filtered.size());
        int toIndex = Math.min(fromIndex + resolvedSize, filtered.size());

        List<RepaymentRecordResponse> records = filtered.subList(fromIndex, toIndex).stream()
                .map(RepaymentRecordResponse::fromEntity)
                .toList();

        return new RepaymentHistoryPageResponse(
                records,
                resolvedPage,
                resolvedSize,
                totalElements,
                totalPages,
                resolvedPage == 0,
                totalPages == 0 || resolvedPage >= totalPages - 1,
                records.isEmpty());
    }
}
