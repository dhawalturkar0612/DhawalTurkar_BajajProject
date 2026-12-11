package com.FinServe.caseManagement.scheduler;

import com.FinServe.caseManagement.entity.Escalation;
import com.FinServe.caseManagement.entity.ServiceRequest;
import com.FinServe.caseManagement.entity.TicketHistory;
import com.FinServe.caseManagement.enums.TicketStatus;
import com.FinServe.caseManagement.repository.EscalationRepository;
import com.FinServe.caseManagement.repository.ServiceRequestRepository;
import com.FinServe.caseManagement.repository.TicketHistoryRepository;
import com.FinServe.caseManagement.service.TicketWorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class SlaEscalationScheduler {

    private final ServiceRequestRepository ticketRepository;
    private final EscalationRepository escalationRepository;
    private final TicketHistoryRepository historyRepository;
    private final TicketWorkflowService workflowService;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void checkSlaBreaches() {
        List<TicketStatus> excluded = List.of(TicketStatus.RESOLVED, TicketStatus.CLOSED, TicketStatus.WAITING_FOR_CUSTOMER);
        List<ServiceRequest> overdue = ticketRepository.findByDueAtBeforeAndSlaBreachedFalseAndStatusNotIn(Instant.now(), excluded);

        for (ServiceRequest ticket : overdue) {
            if (escalationRepository.existsByTicketId(ticket.getId())) {
                continue;
            }
            String oldStatus = ticket.getStatus().name();
            ticket.setSlaBreached(true);
            ticket.setStatus(TicketStatus.ESCALATED);
            ticket.setUpdatedAt(Instant.now());
            ticketRepository.save(ticket);

            escalationRepository.save(Escalation.builder()
                    .ticketId(ticket.getId())
                    .ticketNumber(ticket.getTicketNumber())
                    .escalatedTo("Supervisor / Grievance Redressal Officer")
                    .reason("SLA resolution deadline exceeded")
                    .status("OPEN")
                    .build());

            historyRepository.save(TicketHistory.builder()
                    .ticketId(ticket.getId())
                    .oldStatus(oldStatus)
                    .newStatus(TicketStatus.ESCALATED.name())
                    .changedBy(0L)
                    .changedByName("SLA Monitor")
                    .reason("SLA deadline exceeded; auto-escalated to Supervisor")
                    .build());

            workflowService.notifySafe(ticket.getCustomerUserId(), ticket.getId(), ticket.getTicketNumber(),
                    "SLA_BREACHED", "Ticket " + ticket.getTicketNumber() + " has been escalated for priority attention.");
            log.info("SLA breach detected and escalated for ticket {}", ticket.getTicketNumber());
        }
    }
}
