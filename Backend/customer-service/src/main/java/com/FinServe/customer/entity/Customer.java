package com.FinServe.customer.entity;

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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "phone_masked", length = 20)
    private String phoneMasked;

    @Column(length = 80)
    private String city;

    @Column(name = "customer_code", nullable = false, unique = true, length = 40)
    private String customerCode;
}
