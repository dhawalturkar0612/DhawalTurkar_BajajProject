package com.FinServe.caseManagement.repository;

import com.FinServe.caseManagement.entity.SlaPolicy;
import com.FinServe.caseManagement.enums.TicketPriority;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SlaPolicyRepository extends JpaRepository<SlaPolicy, Long> {
    Optional<SlaPolicy> findByCategoryIdAndPriorityAndActiveTrue(Long categoryId, TicketPriority priority);
}
