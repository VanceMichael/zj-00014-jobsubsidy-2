package com.jsubsidy.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "employers")
public class Employer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String socialCreditCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmployerScale scale;

    private String contactPerson;
    private String contactPhone;

    @Column(nullable = false)
    private Integer employeeCount;

    @Column(nullable = false)
    private Integer insuredCount;
}
