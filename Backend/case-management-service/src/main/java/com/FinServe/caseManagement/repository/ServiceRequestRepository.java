package com.FinServe.caseManagement.repository;

import com.FinServe.caseManagement.entity.ServiceRequest;
import com.FinServe.caseManagement.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    Optional<ServiceRequest> findByTicketNumber(String ticketNumber);

    long countByAssignedEmployeeIdAndStatusIn(Long employeeId, List<TicketStatus> statuses);

    List<ServiceRequest> findByDueAtBeforeAndSlaBreachedFalseAndStatusNotIn(Instant now, List<TicketStatus> excluded);

    @Query("""
        SELECT r FROM ServiceRequest r
        WHERE (:customerId IS NULL OR r.customerId = :customerId)
          AND (:assignedEmployeeId IS NULL OR r.assignedEmployeeId = :assignedEmployeeId)
          AND (:status IS NULL OR r.status = :status)
          AND (:search IS NULL OR LOWER(r.ticketNumber) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(r.subject) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY r.createdAt DESC
        """)
    Page<ServiceRequest> searchTickets(
            @Param("customerId") Long customerId,
            @Param("assignedEmployeeId") Long assignedEmployeeId,
            @Param("status") TicketStatus status,
            @Param("search") String search,
            Pageable pageable);
}
