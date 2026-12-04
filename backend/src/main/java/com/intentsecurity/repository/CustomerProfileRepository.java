package com.intentsecurity.repository;

import com.intentsecurity.model.CustomerProfile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data MongoDB repository for {@link CustomerProfile}.
 *
 * <p>The primary pre-payment look-up pattern is:
 * <ol>
 *   <li>Receive {@code customerId} from the bank's assessment request.</li>
 *   <li>Load the statistical baseline via {@link #findByCustomerId}.</li>
 *   <li>If absent, the baseline service creates an empty/cold-start profile.</li>
 * </ol>
 *
 * <p>All write operations (baseline recalculation) are performed by the
 * {@code BaselineService} — never by the assessment hot-path.
 */
@Repository
public interface CustomerProfileRepository extends MongoRepository<CustomerProfile, String> {

    /**
     * Look up a customer's statistical baseline profile by the bank-assigned
     * customer identifier.  Used on every pre-payment evaluation request.
     *
     * @param customerId bank-assigned, pseudonymous customer identifier (never a name or NIN)
     * @return the profile if it has been computed, or {@code Optional.empty()} for new customers
     */
    Optional<CustomerProfile> findByCustomerId(String customerId);

    /**
     * Check whether a profile exists for the given customer without loading
     * the full document.  Used by the baseline refresh scheduler.
     *
     * @param customerId bank-assigned, pseudonymous customer identifier
     * @return {@code true} if at least one profile document exists
     */
    boolean existsByCustomerId(String customerId);
}
