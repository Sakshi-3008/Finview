package com.intentsecurity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Service-boundary DTO representing a customer's response to a targeted
 * intervention question, including any optional free-text remarks.
 *
 * <h2>Distinction from {@link InterventionResponseRequest}</h2>
 * {@link InterventionResponseRequest} is the raw API-layer bean validated
 * directly from the HTTP request body.  This DTO is used at the service
 * boundary (e.g., {@code SequentialRiskUpdateService.processResponse()})
 * and may be enriched by the controller with additional context before being
 * passed to the service tier.
 *
 * <h2>additionalDetails semantics</h2>
 * The optional {@code additionalDetails} field captures any free-text remarks
 * the customer volunteered alongside their YES/NO answer.  It is stored in the
 * audit trail verbatim and <strong>MUST NOT</strong> contain any authentication
 * secret (PIN, OTP, CVV, password).  The service layer does not parse or act
 * on this text for risk decisions — it is audit evidence only.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterventionResponseDto {

    /**
     * The intervention code that was presented to the customer.
     * Must match the {@code intervention.code} stored in the Assessment document.
     */
    @NotBlank(message = "interventionCode is required")
    private String interventionCode;

    /**
     * The customer's binary answer to the intervention question.
     * Must be {@code "YES"} or {@code "NO"} (case-insensitive;
     * normalised to uppercase by the service layer).
     */
    @NotBlank(message = "answer is required")
    @Pattern(
        regexp = "(?i)^(YES|NO)$",
        message = "answer must be YES or NO"
    )
    private String answer;

    /**
     * Optional free-text customer remarks captured alongside the YES/NO answer.
     *
     * <p>Examples of appropriate additional details:
     * <ul>
     *   <li>"My son called me and said he urgently needed money"</li>
     *   <li>"Someone from the bank rang me about a fraud on my account"</li>
     * </ul>
     *
     * <p>This field is stored in the intervention response audit record and
     * surfaced to human reviewers where applicable.  It is <strong>never</strong>
     * used programmatically to change the risk score.
     */
    private String additionalDetails;

    /**
     * Factory method: creates an {@code InterventionResponseDto} from the
     * API-layer {@link InterventionResponseRequest}, propagating only the
     * fields that the request carries.
     *
     * @param request the validated HTTP request body
     * @return equivalent DTO for service-layer consumption
     */
    public static InterventionResponseDto from(InterventionResponseRequest request) {
        return InterventionResponseDto.builder()
                .interventionCode(request.getInterventionCode())
                .answer(request.getAnswer())
                .build();
    }
}
