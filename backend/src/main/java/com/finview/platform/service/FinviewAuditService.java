package com.finview.platform.service;

import com.finview.platform.model.FinviewAlertDocument;
import com.finview.platform.model.FinviewAuditLogDocument;
import com.finview.platform.repository.FinviewAlertRepository;
import com.finview.platform.repository.FinviewAuditLogRepository;
import com.finview.platform.security.BankContext;
import com.finview.platform.security.FinviewPrincipal;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
public class FinviewAuditService {

    private final FinviewAuditLogRepository auditRepo;
    private final FinviewAlertRepository alertRepo;
    private final SimpMessagingTemplate messagingTemplate;

    public FinviewAuditService(
            FinviewAuditLogRepository auditRepo,
            FinviewAlertRepository alertRepo,
            SimpMessagingTemplate messagingTemplate) {
        this.auditRepo = auditRepo;
        this.alertRepo = alertRepo;
        this.messagingTemplate = messagingTemplate;
    }

    public FinviewAuditLogDocument record(
            String module,
            String action,
            String resourceType,
            String resourceId,
            String summary,
            Map<String, Object> metadata) {
        FinviewPrincipal principal = BankContext.getCurrentPrincipal();
        String bankId = principal != null ? principal.getBankId() : BankContext.DEFAULT_BANK_ID;
        return recordForBank(
                bankId,
                principal != null ? principal.getEmail() : "system@finview.io",
                principal != null ? principal.getRole().name() : "SYSTEM",
                module, action, resourceType, resourceId, summary, metadata);
    }

    public FinviewAuditLogDocument recordForBank(
            String bankId,
            String actorEmail,
            String actorRole,
            String module,
            String action,
            String resourceType,
            String resourceId,
            String summary,
            Map<String, Object> metadata) {
        FinviewAuditLogDocument doc = FinviewAuditLogDocument.builder()
                .bankId(bankId)
                .actorEmail(actorEmail)
                .actorRole(actorRole)
                .module(module)
                .action(action)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .summary(summary)
                .metadata(metadata)
                .timestamp(Instant.now())
                .build();
        FinviewAuditLogDocument saved = auditRepo.save(doc);
        try {
            messagingTemplate.convertAndSend("/topic/audit/" + bankId, saved);
        } catch (Exception ignored) {
        }
        return saved;
    }

    public FinviewAlertDocument emitAlert(
            String bankId,
            String module,
            String severity,
            String title,
            String message,
            String sourceId) {
        FinviewAlertDocument alert = FinviewAlertDocument.builder()
                .bankId(bankId)
                .module(module)
                .severity(severity)
                .title(title)
                .message(message)
                .sourceId(sourceId)
                .acknowledged(false)
                .createdAt(Instant.now())
                .build();
        FinviewAlertDocument saved = alertRepo.save(alert);
        try {
            messagingTemplate.convertAndSend("/topic/alerts/" + bankId, saved);
        } catch (Exception ignored) {
        }
        return saved;
    }
}

