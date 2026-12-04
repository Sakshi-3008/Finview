package com.finview.platform.repository;

import com.finview.platform.model.RecommendationApprovalDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface RecommendationApprovalRepository extends MongoRepository<RecommendationApprovalDocument, String> {
    List<RecommendationApprovalDocument> findByBankIdOrderByUpdatedAtDesc(String bankId);
    List<RecommendationApprovalDocument> findByBankIdAndStatusOrderByUpdatedAtDesc(String bankId, String status);
    Optional<RecommendationApprovalDocument> findByRecommendationKeyAndBankId(String recommendationKey, String bankId);
}

