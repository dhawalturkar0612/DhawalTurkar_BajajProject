package com.FinServe.caseManagement.service;

import com.FinServe.caseManagement.client.CustomerClient;
import com.FinServe.caseManagement.client.NotificationClient;
import com.FinServe.caseManagement.client.ProductClient;
import com.FinServe.caseManagement.dto.*;
import com.FinServe.caseManagement.entity.*;
import com.FinServe.caseManagement.enums.CommentVisibility;
import com.FinServe.caseManagement.enums.TicketPriority;
import com.FinServe.caseManagement.enums.TicketStatus;
import com.FinServe.caseManagement.repository.*;
import com.FinServe.caseManagement.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.Year;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketWorkflowService {

    private final ServiceRequestRepository ticketRepository;
    private final ServiceCategoryRepository categoryRepository;
    private final SlaPolicyRepository slaPolicyRepository;
    private final TicketAssignmentRepository assignmentRepository;
    private final TicketCommentRepository commentRepository;
    private final TicketHistoryRepository historyRepository;
    private final EscalationRepository escalationRepository;
    private final CustomerFeedbackRepository feedbackRepository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;
    private final NotificationClient notificationClient;

    private static final Map<TicketStatus, Set<TicketStatus>> ALLOWED_TRANSITIONS = Map.of(
            TicketStatus.OPEN, Set.of(TicketStatus.ASSIGNED, TicketStatus.IN_PROGRESS, TicketStatus.ESCALATED),
            TicketStatus.ASSIGNED, Set.of(TicketStatus.IN_PROGRESS, TicketStatus.WAITING_FOR_CUSTOMER, TicketStatus.ESCALATED),
            TicketStatus.IN_PROGRESS, Set.of(TicketStatus.WAITING_FOR_CUSTOMER, TicketStatus.RESOLVED, TicketStatus.ESCALATED),
            TicketStatus.WAITING_FOR_CUSTOMER, Set.of(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, TicketStatus.ESCALATED),
            TicketStatus.ESCALATED, Set.of(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED),
            TicketStatus.RESOLVED, Set.of(TicketStatus.CLOSED, TicketStatus.REOPENED),
            TicketStatus.REOPENED, Set.of(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED),
            TicketStatus.CLOSED, Set.of()
    );

    @Transactional
    public ServiceRequest createTicket(CreateTicketRequest req, UserPrincipal principal) {
        if (principal.getCustomerId() == null) {
            throw new SecurityException("Only customers can raise service requests");
        }

        // Validate account ownership via Product Service
        ProductClient.AccountSummary account;
        try {
            account = productClient.validateAccountOwnership(req.getAccountId(), principal.getCustomerId());
        } catch (Exception ex) {
            throw new SecurityException("Invalid account or account does not belong to the authenticated customer");
        }

        ServiceCategory category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Service category not found"));

        int slaMinutes = resolveSlaMinutes(category.getId(), req.getPriority());
        Instant now = Instant.now();
        Instant dueAt = now.plus(Duration.ofMinutes(slaMinutes));
        String ticketNumber = generateTicketNumber();

        ServiceRequest ticket = ServiceRequest.builder()
                .ticketNumber(ticketNumber)
                .customerId(principal.getCustomerId())
                .customerUserId(principal.getUserId())
                .accountId(req.getAccountId())
                .syntheticAccountRef(account.getSyntheticAccountRef())
                .category(category)
                .subject(req.getSubject().trim())
                .description(req.getDescription().trim())
                .priority(req.getPriority())
                .status(TicketStatus.OPEN)
                .createdAt(now)
                .updatedAt(now)
                .dueAt(dueAt)
                .build();

        ticket = ticketRepository.save(ticket);
        recordHistory(ticket.getId(), null, TicketStatus.OPEN.name(), principal.getUserId(), principal.getFullName(), "Ticket created");

        // Workload-aware auto-assignment
        autoAssignAgent(ticket, category.getDepartmentName(), principal.getUserId());

        // Best-effort notification to customer (never fails ticket creation)
        notifySafe(principal.getUserId(), ticket.getId(), ticket.getTicketNumber(),
                "TICKET_CREATED", "Your request " + ticket.getTicketNumber() + " has been created.");

        return ticket;
    }

    public Page<ServiceRequest> searchTickets(UserPrincipal principal, TicketStatus status, String search, int page, int size) {
        Long customerId = null;
        Long assignedEmployeeId = null;
        if ("ROLE_CUSTOMER".equals(principal.getRole())) {
            customerId = principal.getCustomerId();
        } else if ("ROLE_AGENT".equals(principal.getRole())) {
            assignedEmployeeId = principal.getEmployeeId();
        }
        String query = (search != null && !search.isBlank()) ? search.trim() : null;
        return ticketRepository.searchTickets(customerId, assignedEmployeeId, status, query, PageRequest.of(page, size));
    }

    public TicketDetailDto getTicketDetail(Long ticketId, UserPrincipal principal) {
        ServiceRequest ticket = findAuthorizedTicket(ticketId, principal);
        List<TicketComment> comments = "ROLE_CUSTOMER".equals(principal.getRole())
                ? commentRepository.findByTicketIdAndVisibilityOrderByCreatedAtAsc(ticketId, CommentVisibility.CUSTOMER_VISIBLE)
                : commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
        List<TicketHistory> history = historyRepository.findByTicketIdOrderByChangedAtAsc(ticketId);
        CustomerFeedback feedback = feedbackRepository.findByTicketId(ticketId).orElse(null);

        return TicketDetailDto.builder()
                .ticket(ticket)
                .comments(comments)
                .history(history)
                .feedback(feedback)
                .build();
    }

    public ServiceRequest getByTicketNumber(String ticketNumber, UserPrincipal principal) {
        ServiceRequest ticket = ticketRepository.findByTicketNumber(ticketNumber)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found: " + ticketNumber));
        enforceViewAccess(ticket, principal);
        return ticket;
    }

    @Transactional
    public ServiceRequest assignTicket(Long ticketId, AssignTicketRequest req, UserPrincipal principal) {
        ServiceRequest ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

        String oldStatus = ticket.getStatus().name();
        ticket.setAssignedEmployeeId(req.getEmployeeId());
        if (req.getAgentName() != null) {
            ticket.setAssignedAgentName(req.getAgentName());
        }
        if (ticket.getStatus() == TicketStatus.OPEN) {
            ticket.setStatus(TicketStatus.ASSIGNED);
        }
        ticket.setUpdatedAt(Instant.now());
        ticket = ticketRepository.save(ticket);

        assignmentRepository.save(TicketAssignment.builder()
                .ticketId(ticketId)
                .employeeId(req.getEmployeeId())
                .assignedBy(principal.getUserId())
                .active(true)
                .build());

        recordHistory(ticketId, oldStatus, ticket.getStatus().name(), principal.getUserId(),
                principal.getFullName(), "Assigned to agent ID " + req.getEmployeeId());

        if (req.getAgentUserId() != null) {
            notifySafe(req.getAgentUserId(), ticket.getId(), ticket.getTicketNumber(),
                    "TICKET_ASSIGNED", "Ticket " + ticket.getTicketNumber() + " has been assigned to you.");
        }
        return ticket;
    }

    @Transactional
    public ServiceRequest updateStatus(Long ticketId, UpdateStatusRequest req, UserPrincipal principal) {
        ServiceRequest ticket = findAuthorizedTicket(ticketId, principal);
        TicketStatus current = ticket.getStatus();
        TicketStatus target = req.getStatus();

        validateTransition(current, target, req.getResolutionNote(), principal.getRole());

        ticket.setStatus(target);
        ticket.setUpdatedAt(Instant.now());
        if (target == TicketStatus.RESOLVED) {
            ticket.setResolutionNote(req.getResolutionNote().trim());
            ticket.setResolvedAt(Instant.now());
        }
        ticket = ticketRepository.save(ticket);

        recordHistory(ticketId, current.name(), target.name(), principal.getUserId(),
                principal.getFullName(), req.getReason() != null ? req.getReason() : "Status updated to " + target);

        String eventType = target == TicketStatus.RESOLVED ? "TICKET_RESOLVED"
                : (target == TicketStatus.WAITING_FOR_CUSTOMER ? "INFO_REQUESTED" : "STATUS_CHANGED");
        notifySafe(ticket.getCustomerUserId(), ticket.getId(), ticket.getTicketNumber(),
                eventType, "Your ticket " + ticket.getTicketNumber() + " is now " + target + ".");

        return ticket;
    }

    public void validateTransition(TicketStatus current, TicketStatus target, String resolutionNote, String role) {
        Set<TicketStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(target)) {
            throw new IllegalArgumentException("Invalid status transition from " + current + " to " + target);
        }
        if (target == TicketStatus.RESOLVED && (resolutionNote == null || resolutionNote.isBlank())) {
            throw new IllegalArgumentException("Resolution note is required when resolving a ticket");
        }
        if ("ROLE_CUSTOMER".equals(role) && target != TicketStatus.REOPENED && target != TicketStatus.CLOSED) {
            throw new SecurityException("Customers can only close or reopen resolved tickets");
        }
    }

    @Transactional
    public TicketComment addComment(Long ticketId, AddCommentRequest req, UserPrincipal principal) {
        ServiceRequest ticket = findAuthorizedTicket(ticketId, principal);
        CommentVisibility visibility = "ROLE_CUSTOMER".equals(principal.getRole())
                ? CommentVisibility.CUSTOMER_VISIBLE
                : (req.getVisibility() != null ? req.getVisibility() : CommentVisibility.CUSTOMER_VISIBLE);

        TicketComment comment = commentRepository.save(TicketComment.builder()
                .ticketId(ticket.getId())
                .authorId(principal.getUserId())
                .authorName(principal.getFullName())
                .authorRole(principal.getRole())
                .comment(req.getComment().trim())
                .visibility(visibility)
                .build());

        if (visibility == CommentVisibility.CUSTOMER_VISIBLE && !"ROLE_CUSTOMER".equals(principal.getRole())) {
            notifySafe(ticket.getCustomerUserId(), ticket.getId(), ticket.getTicketNumber(),
                    "STATUS_CHANGED", "New comment on ticket " + ticket.getTicketNumber() + ".");
        }
        return comment;
    }

    @Transactional
    public CustomerFeedback submitFeedback(Long ticketId, FeedbackRequest req, UserPrincipal principal) {
        ServiceRequest ticket = findAuthorizedTicket(ticketId, principal);
        if (!"ROLE_CUSTOMER".equals(principal.getRole())) {
            throw new SecurityException("Only customers can submit feedback");
        }
        if (ticket.getStatus() != TicketStatus.RESOLVED && ticket.getStatus() != TicketStatus.CLOSED) {
            throw new IllegalStateException("Feedback can only be submitted for resolved or closed tickets");
        }
        if (feedbackRepository.existsByTicketId(ticketId)) {
            throw new IllegalStateException("Feedback has already been submitted for this ticket");
        }

        return feedbackRepository.save(CustomerFeedback.builder()
                .ticketId(ticketId)
                .customerId(principal.getCustomerId())
                .rating(req.getRating())
                .comments(req.getComments())
                .build());
    }

    public List<TicketHistory> getHistory(Long ticketId, UserPrincipal principal) {
        findAuthorizedTicket(ticketId, principal);
        return historyRepository.findByTicketIdOrderByChangedAtAsc(ticketId);
    }

    public List<Escalation> getEscalations() {
        return escalationRepository.findAllByOrderByEscalatedAtDesc();
    }

    public List<ServiceCategory> listCategories() {
        return categoryRepository.findByActiveTrue();
    }

    public List<SlaPolicy> listSlaPolicies() {
        return slaPolicyRepository.findAll();
    }

    @Transactional
    public SlaPolicy updateSlaPolicy(Long id, int resolutionMinutes) {
        SlaPolicy policy = slaPolicyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("SLA policy not found"));
        policy.setResolutionMinutes(resolutionMinutes);
        return slaPolicyRepository.save(policy);
    }

    public DashboardSummaryDto getDashboardSummary(UserPrincipal principal) {
        List<ServiceRequest> scope;
        if ("ROLE_CUSTOMER".equals(principal.getRole())) {
            scope = ticketRepository.searchTickets(principal.getCustomerId(), null, null, null, PageRequest.of(0, 1000)).getContent();
        } else if ("ROLE_AGENT".equals(principal.getRole())) {
            scope = ticketRepository.searchTickets(null, principal.getEmployeeId(), null, null, PageRequest.of(0, 1000)).getContent();
        } else {
            scope = ticketRepository.findAll();
        }

        long total = scope.size();
        long openBacklog = scope.stream().filter(t -> t.getStatus() != TicketStatus.RESOLVED && t.getStatus() != TicketStatus.CLOSED).count();
        long inProgress = scope.stream().filter(t -> t.getStatus() == TicketStatus.IN_PROGRESS).count();
        long resolved = scope.stream().filter(t -> t.getStatus() == TicketStatus.RESOLVED || t.getStatus() == TicketStatus.CLOSED).count();
        long breached = scope.stream().filter(ServiceRequest::isSlaBreached).count();

        double avgHours = scope.stream()
                .filter(t -> t.getResolvedAt() != null)
                .mapToDouble(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toMinutes() / 60.0)
                .average()
                .orElse(0.0);

        List<CustomerFeedback> feedbacks = feedbackRepository.findAll();
        double csatAvg = feedbacks.stream().mapToInt(CustomerFeedback::getRating).average().orElse(0.0);

        return DashboardSummaryDto.builder()
                .totalTickets(total)
                .openBacklog(openBacklog)
                .inProgress(inProgress)
                .resolved(resolved)
                .slaBreached(breached)
                .avgResolutionHours(Math.round(avgHours * 100.0) / 100.0)
                .csatAverage(Math.round(csatAvg * 100.0) / 100.0)
                .csatResponses(feedbacks.size())
                .build();
    }

    public int resolveSlaMinutes(Long categoryId, TicketPriority priority) {
        return slaPolicyRepository.findByCategoryIdAndPriorityAndActiveTrue(categoryId, priority)
                .map(SlaPolicy::getResolutionMinutes)
                .orElseGet(() -> switch (priority) {
                    case CRITICAL -> 240;
                    case HIGH -> 480;
                    case MEDIUM -> 1440;
                    case LOW -> 2880;
                });
    }

    private void autoAssignAgent(ServiceRequest ticket, String departmentName, Long systemActorId) {
        try {
            List<CustomerClient.EmployeeSummary> candidates = customerClient.getEmployeesByDepartment(departmentName)
                    .stream()
                    .filter(e -> e.isActive() && "ROLE_AGENT".equals(e.getRole()))
                    .toList();

            if (candidates.isEmpty()) {
                return;
            }

            List<TicketStatus> activeStatuses = List.of(TicketStatus.ASSIGNED, TicketStatus.IN_PROGRESS, TicketStatus.WAITING_FOR_CUSTOMER, TicketStatus.ESCALATED);
            CustomerClient.EmployeeSummary chosen = candidates.stream()
                    .min(Comparator.comparingLong((CustomerClient.EmployeeSummary e) ->
                            ticketRepository.countByAssignedEmployeeIdAndStatusIn(e.getEmployeeId(), activeStatuses))
                            .thenComparingLong(CustomerClient.EmployeeSummary::getEmployeeId))
                    .orElse(null);

            if (chosen != null) {
                ticket.setAssignedEmployeeId(chosen.getEmployeeId());
                ticket.setAssignedAgentName(chosen.getFullName());
                ticket.setStatus(TicketStatus.ASSIGNED);
                ticketRepository.save(ticket);

                assignmentRepository.save(TicketAssignment.builder()
                        .ticketId(ticket.getId())
                        .employeeId(chosen.getEmployeeId())
                        .assignedBy(systemActorId)
                        .active(true)
                        .build());

                recordHistory(ticket.getId(), TicketStatus.OPEN.name(), TicketStatus.ASSIGNED.name(),
                        systemActorId, "Auto-Assignment", "Auto-assigned to " + chosen.getFullName());

                notifySafe(chosen.getUserId(), ticket.getId(), ticket.getTicketNumber(),
                        "TICKET_ASSIGNED", "New ticket " + ticket.getTicketNumber() + " assigned to you.");
            }
        } catch (Exception ex) {
            log.warn("Auto-assignment skipped for ticket {} because customer-service was unreachable: {}",
                    ticket.getTicketNumber(), ex.getMessage());
        }
    }

    private ServiceRequest findAuthorizedTicket(Long ticketId, UserPrincipal principal) {
        ServiceRequest ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));
        enforceViewAccess(ticket, principal);
        return ticket;
    }

    private void enforceViewAccess(ServiceRequest ticket, UserPrincipal principal) {
        if ("ROLE_CUSTOMER".equals(principal.getRole()) && !ticket.getCustomerId().equals(principal.getCustomerId())) {
            throw new SecurityException("You are not authorized to access this ticket");
        }
    }

    private void recordHistory(Long ticketId, String oldStatus, String newStatus, Long changedBy, String changedByName, String reason) {
        historyRepository.save(TicketHistory.builder()
                .ticketId(ticketId)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedBy(changedBy)
                .changedByName(changedByName)
                .reason(reason)
                .build());
    }

    public void notifySafe(Long recipientId, Long ticketId, String ticketNumber, String eventType, String message) {
        if (recipientId == null) return;
        try {
            notificationClient.sendNotification(NotificationClient.NotificationPayload.builder()
                    .recipientId(recipientId)
                    .ticketId(ticketId)
                    .ticketNumber(ticketNumber)
                    .eventType(eventType)
                    .message(message)
                    .build());
        } catch (Exception ex) {
            log.warn("Notification delivery failed for ticket {} (event {}): {}", ticketNumber, eventType, ex.getMessage());
        }
    }

    private String generateTicketNumber() {
        long seq = ticketRepository.count() + 1;
        return String.format("FS360-%d-%05d", Year.now().getValue(), seq);
    }
}
