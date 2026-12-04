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
@Document(collection = "finview_recommendation_approvals")
public class RecommendationApprovalDocument {
    @Id
    private String id;

    @Indexed(unique = true)
    private String recommendationKey;

    @Indexed
    private String bankId;
    private String module;
    private String title;
    private String summary;
    private String severity;
    private String recommendedAction;
    private String explanation;
    private String status; // PENDING, APPROVED, REJECTED, MODIFIED
    private Map<String, Object> modifiedParameters;
    private String reviewerEmail;
    private String reviewerRole;
    private String reviewerNotes;
    private Instant createdAt;
    private Instant updatedAt;
}

