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
@Document(collection = "finview_banks")
public class BankDocument {
    @Id
    private String id;

    @Indexed(unique = true)
    private String name;

    private String code;
    private String country;
    private String baseCurrency;
    private String status;
    private Instant createdAt;
}

