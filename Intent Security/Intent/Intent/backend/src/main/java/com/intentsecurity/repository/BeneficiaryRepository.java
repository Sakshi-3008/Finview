package com.intentsecurity.repository;

import com.intentsecurity.model.Beneficiary;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data MongoDB repository for {@link Beneficiary}.
 *
 * <p>Beneficiary intelligence is enriched asynchronously by the baseline service.
 * The hot-path simply reads the latest available enriched document via
 * {@link #findByBeneficiaryId}.  Missing enrichment → null aggregate statistics
 * → feature is treated as UNAVAILABLE (not zero) by the feature builder.
 */
@Repository
public interface BeneficiaryRepository extends MongoRepository<Beneficiary, String> {

    /**
     * Primary pre-payment look-up: retrieve beneficiary intelligence by the
     * bank-assigned beneficiary identifier.
     *
     * @param beneficiaryId bank-assigned, pseudonymous beneficiary identifier
     * @return enriched beneficiary record if it exists; {@code empty()} for first-time beneficiaries
     */
    Optional<Beneficiary> findByBeneficiaryId(String beneficiaryId);

    /**
     * Find all beneficiaries flagged as known mule accounts.
     * Used by the beneficiary intelligence refresh job and reporting endpoints.
     *
     * @param isKnownMule {@code true} to retrieve confirmed mule accounts
     * @return list of known-mule beneficiary records
     */
    List<Beneficiary> findByIsKnownMule(Boolean isKnownMule);

    /**
     * Find all beneficiaries whose risk score meets or exceeds a given threshold.
     * Used by risk analysts to review high-risk beneficiaries.
     *
     * @param minRiskScore lower bound (inclusive) of the risk score range (0.0–1.0)
     * @return beneficiaries with {@code riskScore >= minRiskScore}
     */
    List<Beneficiary> findByRiskScoreGreaterThanEqual(Double minRiskScore);
}
