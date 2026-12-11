package com.FinServe.caseManagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "escalations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Escalation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_id", nullable = false, unique = true)
    private Long ticketId;

    @Column(name = "ticket_number", length = 40)
    private String ticketNumber;

    @Column(name = "escalated_to", nullable = false, length = 120)
    private String escalatedTo;

    @Column(nullable = false, length = 255)
    private String reason;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "OPEN";

    @Column(name = "escalated_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant escalatedAt = Instant.now();
}
