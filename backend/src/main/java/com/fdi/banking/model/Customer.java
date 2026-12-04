package com.fdi.banking.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "fdi_customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {
    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    private String name;

    private String contact;

    @Indexed(unique = true, sparse = true)
    private String email;

    private String status;

    private String dob;
    private String employmentType;
    private String occupation;
    private String city;

    @Builder.Default
    private boolean onboardingCompleted = false;
}
