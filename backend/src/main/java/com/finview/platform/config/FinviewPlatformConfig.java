package com.finview.platform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

/**
 * Provides a lightweight synchronization-aware PlatformTransactionManager so
 * Digital Twin @Transactional methods and @TransactionalEventListener(AFTER_COMMIT)
 * hooks execute deterministically over MongoDB repositories without requiring a JPA
 * DataSource or replica-set multi-document transaction session.
 */
@Configuration
public class FinviewPlatformConfig {

    @Bean
    public PlatformTransactionManager transactionManager() {
        return new AbstractPlatformTransactionManager() {
            @Override
            protected Object doGetTransaction() throws TransactionException {
                return new Object();
            }

            @Override
            protected void doBegin(Object transaction, TransactionDefinition definition) throws TransactionException {
                // No-op lightweight transaction boundary for MongoDB + event synchronization
            }

            @Override
            protected void doCommit(DefaultTransactionStatus status) throws TransactionException {
                // Spring executes registered AFTER_COMMIT synchronizations around this commit
            }

            @Override
            protected void doRollback(DefaultTransactionStatus status) throws TransactionException {
                // No-op
            }
        };
    }
}

