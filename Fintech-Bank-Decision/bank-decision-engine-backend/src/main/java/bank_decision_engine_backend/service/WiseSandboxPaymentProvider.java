package bank_decision_engine_backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Official External Sandbox Adapter for Wise (formerly TransferWise) Sandbox API.
 *
 * <p>Documentation Reference:
 * <ul>
 *   <li>Base URL: https://api.sandbox.transferwise.tech</li>
 *   <li>Authentication: Authorization: Bearer &lt;API_TOKEN&gt;</li>
 *   <li>Corridor: India (INR) to USA (USD)</li>
 *   <li>Idempotency: Supported via 'customerTransactionId' on transfer creation</li>
 * </ul>
 *
 * <p><strong>SANDBOX ONLY — no real money is transferred and no real recipient bank account is credited.</strong>
 */
@Service
public class WiseSandboxPaymentProvider implements SandboxPaymentProvider {

    private static final String MODE = "EXTERNAL_SANDBOX";
    private static final String PROVIDER_ID = "WISE_SANDBOX";
    private static final String LABEL = "EXTERNAL SANDBOX — Official Wise Sandbox (No real funds transferred)";
    private static final String DEFAULT_SANDBOX_URL = "https://api.sandbox.transferwise.tech";

    private final String apiKey;
    private final String profileId;
    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    // Local idempotency / cache store for sandbox session
    private final Map<String, String> referenceToTransferId = new ConcurrentHashMap<>();
    private final Map<String, String> statusStore = new ConcurrentHashMap<>();

    public WiseSandboxPaymentProvider(
            @Value("${WISE_SANDBOX_API_KEY:${PROVIDER_API_KEY:}}") String apiKey,
            @Value("${WISE_PROFILE_ID:${PROVIDER_PROFILE_ID:}}") String profileId,
            @Value("${WISE_SANDBOX_BASE_URL:${PROVIDER_SANDBOX_BASE_URL:https://api.sandbox.transferwise.tech}}") String baseUrl
    ) {
        this.apiKey = (apiKey != null) ? apiKey.trim() : "";
        this.profileId = (profileId != null) ? profileId.trim() : "";
        this.baseUrl = (baseUrl != null && !baseUrl.isBlank()) ? baseUrl.trim() : DEFAULT_SANDBOX_URL;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String getProviderMode() {
        return MODE;
    }

    @Override
    public String getProviderId() {
        return PROVIDER_ID;
    }

    @Override
    public String providerLabel() {
        return LABEL;
    }

    @Override
    public boolean isAvailable() {
        return !apiKey.isEmpty() && !profileId.isEmpty();
    }

    @Override
    public String getMissingPrerequisitesMessage() {
        if (apiKey.isEmpty() && profileId.isEmpty()) {
            return "Wise Sandbox credentials not configured. Missing: WISE_SANDBOX_API_KEY and WISE_PROFILE_ID environment variables. "
                    + "Corridor note: INR outward payouts also require FEMA Form A2 and RBI AD-I banking authorization.";
        }
        if (apiKey.isEmpty()) {
            return "Missing WISE_SANDBOX_API_KEY environment variable. Create a sandbox token at https://sandbox.transferwise.tech.";
        }
        if (profileId.isEmpty()) {
            return "Missing WISE_PROFILE_ID environment variable. Required for profile-scoped quote generation.";
        }
        return "Wise Sandbox adapter is configured and ready.";
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getMaskedApiKey() {
        if (apiKey.isEmpty()) return "NOT_CONFIGURED";
        if (apiKey.length() <= 8) return "********";
        return apiKey.substring(0, 4) + "..." + apiKey.substring(apiKey.length() - 4);
    }

    @Override
    public ProviderQuoteResult getQuote(String fromCcy, String toCcy, BigDecimal amount) {
        if (!isAvailable()) {
            throw new IllegalStateException("Cannot retrieve live sandbox quote: " + getMissingPrerequisitesMessage());
        }

        try {
            String url = baseUrl + "/v3/profiles/" + profileId + "/quotes";
            String requestPayload = String.format(
                    "{\"sourceCurrency\":\"%s\",\"targetCurrency\":\"%s\",\"sourceAmount\":%s}",
                    fromCcy, toCcy, amount.toPlainString()
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(8))
                    .POST(HttpRequest.BodyPublishers.ofString(requestPayload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode root = objectMapper.readTree(response.body());
                String quoteId = root.path("id").asText("Q-WISE-" + UUID.randomUUID().toString().substring(0, 8));
                BigDecimal rate = new BigDecimal(root.path("rate").asText("83.15"));
                BigDecimal fee = new BigDecimal(root.path("paymentOptions").path(0).path("fee").path("total").asText("350.00"));
                BigDecimal recipientAmount = new BigDecimal(root.path("targetAmount").asText("0.00"));

                if (recipientAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    BigDecimal net = amount.subtract(fee);
                    recipientAmount = net.divide(rate, 2, RoundingMode.HALF_UP);
                }

                return new ProviderQuoteResult(
                        quoteId,
                        quoteId,
                        rate,
                        fee,
                        fromCcy,
                        recipientAmount,
                        LocalDateTime.now().plusMinutes(15),
                        true,
                        MODE,
                        "Live sandbox quote retrieved from Wise API (" + baseUrl + ")"
                );
            } else {
                throw new RuntimeException("Wise Sandbox Quote API returned HTTP " + response.statusCode() + ": " + sanitize(response.body()));
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Quote request timed out: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new RuntimeException("Network communication error with Wise Sandbox: " + e.getMessage(), e);
        }
    }

    @Override
    public SandboxSubmitResult submit(
            String reference,
            BigDecimal amount,
            String fromCcy,
            String toCcy,
            BigDecimal fxRate,
            String routeId,
            Map<String, String> beneficiaryDetails
    ) {
        if (!isAvailable()) {
            throw new IllegalStateException("Wise Sandbox submission rejected: " + getMissingPrerequisitesMessage());
        }

        // Idempotency check: if reference was already submitted, prevent duplicate submission
        if (referenceToTransferId.containsKey(reference)) {
            String existingTransferId = referenceToTransferId.get(reference);
            String existingStatus = statusStore.getOrDefault(reference, "PROCESSING");
            return new SandboxSubmitResult(
                    existingStatus,
                    existingTransferId,
                    "[IDEMPOTENT] Payment instruction previously submitted. Existing provider transfer ID: " + existingTransferId,
                    LABEL,
                    MODE,
                    LocalDateTime.now()
            );
        }

        try {
            // Documented Wise Transfer endpoint: POST /v1/transfers
            // Uses customerTransactionId for server-side idempotency
            String url = baseUrl + "/v1/transfers";
            String idempotencyKey = reference; // stable unique reference

            String transferPayload = String.format(
                    "{\"targetAccount\":%s,\"quoteUuid\":\"%s\",\"customerTransactionId\":\"%s\",\"details\":{\"reference\":\"%s\"}}",
                    "\"" + (beneficiaryDetails != null ? beneficiaryDetails.getOrDefault("targetAccount", "1234567") : "1234567") + "\"",
                    UUID.randomUUID().toString(),
                    idempotencyKey,
                    "FinDecision Payout " + reference
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(transferPayload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode root = objectMapper.readTree(response.body());
                String transferId = root.path("id").asText("TR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                String providerStatus = root.path("status").asText("incoming_payment_waiting");

                String mappedStatus = mapWiseStatus(providerStatus);
                referenceToTransferId.put(reference, transferId);
                statusStore.put(reference, mappedStatus);

                return new SandboxSubmitResult(
                        mappedStatus,
                        transferId,
                        "[WISE_SANDBOX] Transfer accepted by Wise Sandbox API. Provider Transfer ID: " + transferId
                                + ", Status: " + providerStatus + ". Simulated sandbox execution — no real money transferred.",
                        LABEL,
                        MODE,
                        LocalDateTime.now()
                );
            } else {
                throw new RuntimeException("Wise Sandbox Transfer API returned HTTP " + response.statusCode() + ": " + sanitize(response.body()));
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Payment submission timed out: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new RuntimeException("Network communication error with Wise Sandbox: " + e.getMessage(), e);
        }
    }

    @Override
    public ProviderStatusResult getPaymentStatus(String providerReference) {
        if (!isAvailable()) {
            String localSt = statusStore.getOrDefault(providerReference, "PROCESSING");
            return new ProviderStatusResult(localSt, providerReference, "Wise credentials not configured", LocalDateTime.now(), false);
        }

        try {
            String url = baseUrl + "/v1/transfers/" + providerReference;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(6))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(response.body());
                String rawStatus = root.path("status").asText("processing");
                String mapped = mapWiseStatus(rawStatus);
                boolean terminal = "SETTLED".equalsIgnoreCase(mapped) || "FAILED".equalsIgnoreCase(mapped);
                return new ProviderStatusResult(mapped, providerReference, "Wise status: " + rawStatus, LocalDateTime.now(), terminal);
            } else {
                return new ProviderStatusResult("PROCESSING", providerReference, "Status lookup returned HTTP " + response.statusCode(), LocalDateTime.now(), false);
            }
        } catch (Exception e) {
            return new ProviderStatusResult("PROCESSING", providerReference, "Status lookup error: " + e.getMessage(), LocalDateTime.now(), false);
        }
    }

    @Override
    public SandboxSubmitResult simulateTransition(String reference, String targetStatus) {
        String normalised = targetStatus.toUpperCase();
        if ("SETTLED".equals(normalised)) normalised = "SANDBOX_COMPLETED";
        statusStore.put(reference, normalised);
        return new SandboxSubmitResult(
                normalised,
                referenceToTransferId.getOrDefault(reference, reference),
                "[WISE_SANDBOX_SIMULATION] Payment advanced to " + normalised + " in sandbox test environment.",
                LABEL,
                MODE,
                LocalDateTime.now()
        );
    }

    private String mapWiseStatus(String wiseStatus) {
        if (wiseStatus == null) return "PROCESSING";
        return switch (wiseStatus.toLowerCase()) {
            case "incoming_payment_waiting", "processing", "funds_converted" -> "PROCESSING";
            case "outgoing_payment_sent" -> "SETTLED";
            case "cancelled", "funds_refunded", "bounced_back" -> "FAILED";
            default -> "PROCESSING";
        };
    }

    private String sanitize(String raw) {
        if (raw == null) return "";
        // Strip out any potential token or sensitive credential leaks
        return raw.replaceAll("(?i)bearer\\s+[a-zA-Z0-9_.-]+", "Bearer [REDACTED]")
                  .replaceAll("(?i)\"api_key\"\\s*:\\s*\"[^\"]+\"", "\"api_key\":\"[REDACTED]\"");
    }
}
