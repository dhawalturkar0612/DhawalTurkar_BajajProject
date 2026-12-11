package com.FinServe.caseManagement.repository;

import com.FinServe.caseManagement.entity.CustomerFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerFeedbackRepository extends JpaRepository<CustomerFeedback, Long> {
    boolean existsByTicketId(Long ticketId);
    Optional<CustomerFeedback> findByTicketId(Long ticketId);
}
