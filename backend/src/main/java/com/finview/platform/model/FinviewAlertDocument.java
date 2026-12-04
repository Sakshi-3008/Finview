package com.finview.platform.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "finview_alerts")
public class FinviewAlertDocument {
    @Id
    private String id;

    @Indexed
    private String bankId;
    private String module;
    private String severity; // CRITICAL, HIGH, MEDIUM, LOW
    private String title;
    private String message;
    private String sourceId;
    private boolean acknowledged;
    private String acknowledgedBy;
    private Instant createdAt;
}

