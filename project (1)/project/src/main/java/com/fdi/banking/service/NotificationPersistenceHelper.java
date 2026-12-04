package com.fdi.banking.service;

import com.fdi.banking.model.Notification;
import com.fdi.banking.repository.NotificationRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class NotificationPersistenceHelper {

    private final NotificationRepository notifications;

    public NotificationPersistenceHelper(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Notification insertInNewTransaction(Notification entity) {
        return notifications.saveAndFlush(entity);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public Optional<Notification> findByDeduplicationKeyInNewTransaction(String deduplicationKey) {
        return notifications.findByDeduplicationKey(deduplicationKey);
    }
}

