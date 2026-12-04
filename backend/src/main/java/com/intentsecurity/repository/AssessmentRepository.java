package com.intentsecurity.repository;

import com.intentsecurity.model.Assessment;
import com.intentsecurity.model.AssessmentStatus;
import com.intentsecurity.model.EvidenceSufficiency;
import com.intentsecurity.model.Recommendation;
import com.intentsecurity.model.RiskLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data MongoDB repository for {@link Assessment}.
 *
 * <p>The Assessment collection is the primary audit ledger for the service.
 * Query patterns cover:
 * <ul>
 *   <li>Assessment retrieval by identifier (REST GET endpoint)</li>
 *   <li>Sequential update look-up (intervention response endpoint)</li>
 *   <li>Paginated list with multi-filter support (history / dashboard endpoint)</li>
 *   <li>Offline evaluation queries (model calibration)</li>
 * </ul>
 */
@Repository
public interface AssessmentRepository extends MongoRepository<Assessment, String> {

    // ------------------------------------------------------------------
    //  Primary key look-ups
    // ------------------------------------------------------------------

    /**
     * Retrieve an assessment by its unique service-assigned identifier.
     * Used by the GET /intent/{assessmentId} endpoint.
     *
     * @param assessmentId service-assigned assessment identifier
     * @return the assessment, or {@code empty()} if not found (→ HTTP 404)
     */
    Optional<Assessment> findByAssessmentId(String assessmentId);

    /**
     * Retrieve the most recent assessment for a given bank transaction.
     * Prevents duplicate assessments from being created for the same transaction.
     *
     * @param transactionId bank-assigned transaction identifier
     * @return most recent assessment for this transaction, or {@code empty()}
     */
    Optional<Assessment> findTopByTransactionIdOrderByCreatedAtDesc(String transactionId);

    // ------------------------------------------------------------------
    //  Customer history (dashboard / list endpoint)
    // ------------------------------------------------------------------

    /**
     * Retrieve all assessments for a customer, newest first.
     * Supports dashboard history view on the frontend.
     *
     * @param customerId bank-assigned, pseudonymous customer identifier
     * @param pageable   pagination and sorting parameters
     * @return page of assessments for this customer
     */
    Page<Assessment> findByCustomerIdOrderByCreatedAtDesc(String customerId, Pageable pageable);

    // ------------------------------------------------------------------
    //  Multi-filter list (GET /intent?filters)
    // ------------------------------------------------------------------

    /**
     * Filter assessments by risk level (for analyst dashboards).
     *
     * @param riskLevel target risk band
     * @param pageable  pagination parameters
     * @return page of matching assessments
     */
    Page<Assessment> findByRiskLevel(RiskLevel riskLevel, Pageable pageable);

    /**
     * Filter assessments by recommendation type.
     *
     * @param recommendation target recommendation
     * @param pageable        pagination parameters
     * @return page of matching assessments
     */
    Page<Assessment> findByRecommendation(Recommendation recommendation, Pageable pageable);

    /**
     * Filter assessments by lifecycle status (e.g., awaiting intervention response).
     *
     * @param assessmentStatus target status
     * @param pageable         pagination parameters
     * @return page of matching assessments
     */
    Page<Assessment> findByAssessmentStatus(AssessmentStatus assessmentStatus, Pageable pageable);

    /**
     * Filter assessments within a creation date range; supports the date-range
     * filter on the list endpoint.
     *
     * <p>Data-leakage: this query uses {@code createdAt}, not transaction timestamps,
     * so there is no risk of future data contaminating feature derivation.
     *
     * @param from     start of date range (inclusive)
     * @param to       end of date range (inclusive)
     * @param pageable pagination parameters
     * @return page of assessments created within the range
     */
    Page<Assessment> findByCreatedAtBetween(Instant from, Instant to, Pageable pageable);

    /**
     * Combined filter: customer + risk level.
     * Common analyst query pattern: "all HIGH risk assessments for customer X".
     *
     * @param customerId bank-assigned, pseudonymous customer identifier
     * @param riskLevel  target risk band
     * @param pageable   pagination parameters
     * @return page of matching assessments
     */
    Page<Assessment> findByCustomerIdAndRiskLevel(
            String customerId,
            RiskLevel riskLevel,
            Pageable pageable
    );

    // ------------------------------------------------------------------
    //  Sequential update look-up
    // ------------------------------------------------------------------

    /**
     * Find all assessments that are awaiting a customer intervention response.
     * Used by the intervention-timeout monitoring job.
     *
     * @return list of assessments in NEEDS_VERIFICATION state
     */
    List<Assessment> findByAssessmentStatus(AssessmentStatus assessmentStatus);

    // ------------------------------------------------------------------
    //  Offline evaluation queries
    // ------------------------------------------------------------------

    /**
     * Retrieve all assessments for a customer created before the assessment
     * timestamp.  Used to check for amount escalation patterns during feature
     * engineering — respects the data-leakage rule.
     *
     * @param customerId      bank-assigned, pseudonymous customer identifier
     * @param beforeTimestamp exclusive upper timestamp bound
     * @return chronologically descending list of prior assessments
     */
    List<Assessment> findByCustomerIdAndCreatedAtBeforeOrderByCreatedAtDesc(
            String customerId,
            Instant beforeTimestamp
    );

    /**
     * Count of assessments with a specific evidence sufficiency level.
     * Used during model calibration to understand assessment coverage quality.
     *
     * @param evidenceSufficiency target sufficiency level
     * @return count of assessments at this sufficiency level
     */
    long countByEvidenceSufficiency(EvidenceSufficiency evidenceSufficiency);
}
