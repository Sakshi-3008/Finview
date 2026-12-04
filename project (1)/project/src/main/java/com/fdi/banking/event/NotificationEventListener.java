package com.fdi.banking.event;

import com.fdi.banking.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

    private final NotificationService notificationService;

    public NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onNegotiationLifecycleEvent(NegotiationLifecycleEvent event) {
        log.debug("Received lifecycle event AFTER_COMMIT: {}", event.eventType());
        try {
            notificationService.dispatchLifecycleEvent(event);
        } catch (Exception e) {
            log.error("Unhandled exception in AFTER_COMMIT notification listener for event {}: {}", event.eventType(), e.getMessage(), e);
        }
    }
}

