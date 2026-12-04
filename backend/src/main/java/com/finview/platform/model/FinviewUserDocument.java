package com.finview.platform.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "finview_users")
public class FinviewUserDocument {
    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private String passwordHash;
    private String displayName;
    private FinviewRole role;

    @Indexed
    private String bankId;
    private String bankName;

    private String linkedCustomerId;

    @Builder.Default
    private boolean active = true;

    // 2FA One-Time Password
    private String otpCode;
    private Instant otpExpiresAt;

    // 2FA Biometric Face ID
    @Builder.Default
    private boolean faceRegistered = false;
    private String faceData;
    private Instant faceRegisteredAt;

    private Instant createdAt;
    private Instant updatedAt;
}

