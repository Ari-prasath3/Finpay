package com.finpay.customer.entity;


import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

    @Entity
    @Table(name = "customer")
    @Data
    public class Customer {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "customer_id", nullable = false, unique = true)
        private String customerId;

        @Column(name = "first_name", nullable = false)
        private String firstName;

        @Column(name = "last_name", nullable = false)
        private String lastName;

        @Column(nullable = false, unique = true)
        private String email;

        @Column(name = "created_at", nullable = false)
        private LocalDateTime createdAt;



}
