package com.fdi.banking.service;

import com.fdi.banking.model.Notification;
import com.fdi.banking.repository.NotificationRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class NotificationPersistenceHelper {

    private final NotificationRepository notifications;

    public NotificationPersistenceHelper(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    public Notification insertInNewTransaction(Notification entity) {
        return notifications.save(entity);
    }

    public Optional<Notification> findByDeduplicationKeyInNewTransaction(String deduplicationKey) {
        return notifications.findByDeduplicationKey(deduplicationKey);
    }
}
