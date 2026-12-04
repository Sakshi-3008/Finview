package com.fdi.banking.service;

import com.fdi.banking.dto.RepaymentHistoryDTO.*;
import com.fdi.banking.model.NegotiationRequest;
import com.fdi.banking.model.RepaymentHistory;
import com.fdi.banking.repository.NegotiationRequestRepository;
import com.fdi.banking.repository.RepaymentHistoryRepository;
import com.fdi.banking.security.UserPrincipal;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional(readOnly = true)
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

    @Transactional(readOnly = true)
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

        // Note: Under the approved platform architecture, all active CREDIT_MANAGER
        // users have pooled access
        // to negotiation cases in the shared review queue. Individual manager
        // assignment isolation is not
        // part of the approved business policy. Customer identity is derived strictly
        // on the server side
        // from the authorized negotiation case.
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

        Specification<RepaymentHistory> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("customerId"), customerId));

            if (finalLoanAccount != null) {
                predicates.add(cb.equal(root.get("loanAccount"), finalLoanAccount));
            }

            if (finalStatus != null) {
                predicates.add(cb.equal(cb.upper(root.get("status")), finalStatus));
            }

            if (finalSource != null) {
                if ("IMPORTED_LEDGER".equals(finalSource)) {
                    predicates.add(cb.or(
                            cb.equal(root.get("source"), "IMPORTED_LEDGER"),
                            cb.isNull(root.get("source")),
                            cb.equal(root.get("source"), "")));
                } else {
                    predicates.add(cb.equal(root.get("source"), finalSource));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // Stable sorting: recordedAt DESC, id DESC
        Pageable pageable = PageRequest.of(
                resolvedPage,
                resolvedSize,
                Sort.by(Sort.Order.desc("recordedAt"), Sort.Order.desc("id")));

        Page<RepaymentHistory> pageResult = repaymentHistoryRepository.findAll(spec, pageable);

        List<RepaymentRecordResponse> records = pageResult.getContent().stream()
                .map(RepaymentRecordResponse::fromEntity)
                .toList();

        return new RepaymentHistoryPageResponse(
                records,
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.isFirst(),
                pageResult.isLast(),
                pageResult.isEmpty());
    }
}
