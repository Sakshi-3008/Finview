package com.finview.platform.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "finview_audit_logs")
public class FinviewAuditLogDocument {
    @Id
    private String id;

    @Indexed
    private String bankId;
    private String actorEmail;
    private String actorRole;
    private String module;
    private String action;
    private String resourceType;
    private String resourceId;
    private String summary;
    private Map<String, Object> metadata;

    @Indexed
    private Instant timestamp;
}

