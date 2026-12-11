package com.FinServe.caseManagement.repository;

import com.FinServe.caseManagement.entity.Escalation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EscalationRepository extends JpaRepository<Escalation, Long> {
    boolean existsByTicketId(Long ticketId);
    List<Escalation> findAllByOrderByEscalatedAtDesc();
}
