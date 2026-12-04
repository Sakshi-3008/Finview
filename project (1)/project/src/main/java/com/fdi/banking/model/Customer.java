package com.fdi.banking.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {
    @Id
    @Column(length = 50)
    private String id;

    @Column(nullable = false)
    private String name;

    private String contact;

    @Column(unique = true)
    private String email;

    private String status;

    private String dob;
    private String employmentType;
    private String occupation;
    private String city;

    @Builder.Default
    private boolean onboardingCompleted = false;
}
