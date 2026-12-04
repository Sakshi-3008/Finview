package com.finview.platform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableMongoRepositories(basePackages = {
        "com.finview",
        "com.liquidex",
        "com.intentsecurity",
        "com.fdi.banking",
        "bank_decision_engine_backend"
})
@EnableScheduling
public class FinviewMongoConfig {
}

