package com.FinServe.caseManagement.entity;

import com.FinServe.caseManagement.enums.TicketPriority;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sla_policies", uniqueConstraints = @UniqueConstraint(columnNames = {"category_id", "priority"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SlaPolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private ServiceCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketPriority priority;

    @Column(name = "resolution_minutes", nullable = false)
    private int resolutionMinutes;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
