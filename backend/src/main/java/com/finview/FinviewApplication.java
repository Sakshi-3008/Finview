package com.finview;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@SpringBootApplication(scanBasePackages = {
        "com.finview",
        "com.liquidex",
        "com.intentsecurity",
        "com.fdi.banking",
        "bank_decision_engine_backend"
})
public class FinviewApplication {

    static {
        if (System.getProperty("java.net.preferIPv6Addresses") == null) {
            System.setProperty("java.net.preferIPv6Addresses", "true");
        }
        loadDotEnv();
    }

    public static void main(String[] args) {
        if (System.getProperty("java.net.preferIPv6Addresses") == null) {
            System.setProperty("java.net.preferIPv6Addresses", "true");
        }
        loadDotEnv();
        SpringApplication.run(FinviewApplication.class, args);
    }

    private static void loadDotEnv() {
        List<Path> candidates = List.of(
                Paths.get(".env"),
                Paths.get("../.env"),
                Paths.get("../../.env")
        );
        for (Path envFile : candidates) {
            if (Files.exists(envFile) && Files.isRegularFile(envFile)) {
                try {
                    for (String rawLine : Files.readAllLines(envFile)) {
                        String line = rawLine.trim();
                        if (line.isEmpty() || line.startsWith("#")) {
                            continue;
                        }
                        int eq = line.indexOf('=');
                        if (eq > 0) {
                            String key = line.substring(0, eq).trim();
                            String val = line.substring(eq + 1).trim();
                            if ((val.startsWith("\"") && val.endsWith("\""))
                                    || (val.startsWith("'") && val.endsWith("'"))) {
                                val = val.substring(1, val.length() - 1);
                            }
                            if (!key.isEmpty() && System.getProperty(key) == null && System.getenv(key) == null) {
                                System.setProperty(key, val);
                            }
                        }
                    }
                    break;
                } catch (IOException ignored) {
                }
            }
        }
    }
}
