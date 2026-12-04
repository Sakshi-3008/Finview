package com.fdi.banking.event;

import com.fdi.banking.model.Enums.Role;

public record NegotiationLifecycleEvent(
        String eventType,
        String requestId,
        String customerId,
        String actorId,
        Role actorRole,
        String proposalId,
        Integer proposalVersion,
        String messageId,
        String detailMessage,
        String twinSnapshotId
) {

    public static NegotiationLifecycleEvent customerOnboarded(String customerId, String twinSnapshotId) {
        return new NegotiationLifecycleEvent("CUSTOMER_ONBOARDED", null, customerId, customerId, Role.CUSTOMER, null, null, null, null, twinSnapshotId);
    }

    public static NegotiationLifecycleEvent customerProfileUpdated(String customerId, String twinSnapshotId) {
        return new NegotiationLifecycleEvent("CUSTOMER_PROFILE_UPDATED", null, customerId, customerId, Role.CUSTOMER, null, null, null, null, twinSnapshotId);
    }

    public static NegotiationLifecycleEvent negotiationSubmitted(String requestId, String customerId, String actorId) {
        return new NegotiationLifecycleEvent("NEGOTIATION_SUBMITTED", requestId, customerId, actorId, Role.CUSTOMER, null, null, null, null, null);
    }

    public static NegotiationLifecycleEvent proposalApproved(String requestId, String customerId, String proposalId, int version, String managerId) {
        return new NegotiationLifecycleEvent("PROPOSAL_APPROVED", requestId, customerId, managerId, Role.CREDIT_MANAGER, proposalId, version, null, null, null);
    }

    public static NegotiationLifecycleEvent modificationRequested(String requestId, String customerId, String messageId, String message) {
        return new NegotiationLifecycleEvent("MODIFICATION_REQUESTED", requestId, customerId, customerId, Role.CUSTOMER, null, null, messageId, message, null);
    }

    public static NegotiationLifecycleEvent proposalAccepted(String requestId, String customerId, int version) {
        return new NegotiationLifecycleEvent("PROPOSAL_ACCEPTED", requestId, customerId, customerId, Role.CUSTOMER, null, version, null, null, null);
    }

    public static NegotiationLifecycleEvent proposalDeclined(String requestId, String customerId, int version, String managerId, String reason) {
        return new NegotiationLifecycleEvent("PROPOSAL_DECLINED", requestId, customerId, managerId, Role.CREDIT_MANAGER, null, version, null, reason, null);
    }

    public static NegotiationLifecycleEvent restructuringFinalized(String requestId, String customerId, String proposalId, int version, String managerId) {
        return new NegotiationLifecycleEvent("RESTRUCTURING_FINALIZED", requestId, customerId, managerId, Role.CREDIT_MANAGER, proposalId, version, null, null, null);
    }

    public static NegotiationLifecycleEvent chatMessageSent(String requestId, String customerId, String messageId, String actorId, Role actorRole, String message) {
        return new NegotiationLifecycleEvent("CHAT_MESSAGE_SENT", requestId, customerId, actorId, actorRole, null, null, messageId, message, null);
    }
}
