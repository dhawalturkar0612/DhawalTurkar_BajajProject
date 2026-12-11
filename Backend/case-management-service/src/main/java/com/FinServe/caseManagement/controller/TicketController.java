package com.FinServe.caseManagement.controller;

import com.FinServe.caseManagement.dto.*;
import com.FinServe.caseManagement.entity.*;
import com.FinServe.caseManagement.enums.TicketStatus;
import com.FinServe.caseManagement.security.UserPrincipal;
import com.FinServe.caseManagement.service.TicketWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketWorkflowService workflowService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ServiceRequest> createTicket(
            @Valid @RequestBody CreateTicketRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workflowService.createTicket(request, principal));
    }

    @GetMapping
    public ResponseEntity<Page<ServiceRequest>> searchTickets(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(workflowService.searchTickets(principal, status, search, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketDetailDto> getTicketDetail(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(workflowService.getTicketDetail(id, principal));
    }

    @GetMapping("/number/{ticketNumber}")
    public ResponseEntity<ServiceRequest> getByTicketNumber(
            @PathVariable String ticketNumber,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(workflowService.getByTicketNumber(ticketNumber, principal));
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ResponseEntity<ServiceRequest> assignTicket(
            @PathVariable Long id,
            @Valid @RequestBody AssignTicketRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(workflowService.assignTicket(id, request, principal));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ServiceRequest> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(workflowService.updateStatus(id, request, principal));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<TicketComment> addComment(
            @PathVariable Long id,
            @Valid @RequestBody AddCommentRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workflowService.addComment(id, request, principal));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<TicketHistory>> getHistory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(workflowService.getHistory(id, principal));
    }

    @PostMapping("/{id}/feedback")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerFeedback> submitFeedback(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workflowService.submitFeedback(id, request, principal));
    }

    @GetMapping("/escalations")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ResponseEntity<List<Escalation>> getEscalations() {
        return ResponseEntity.ok(workflowService.getEscalations());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<ServiceCategory>> getCategories() {
        return ResponseEntity.ok(workflowService.listCategories());
    }

    @GetMapping("/sla-policies")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ResponseEntity<List<SlaPolicy>> getSlaPolicies() {
        return ResponseEntity.ok(workflowService.listSlaPolicies());
    }

    @PatchMapping("/sla-policies/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SlaPolicy> updateSlaPolicy(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer minutes = body.get("resolutionMinutes");
        if (minutes == null || minutes <= 0) {
            throw new IllegalArgumentException("resolutionMinutes must be positive");
        }
        return ResponseEntity.ok(workflowService.updateSlaPolicy(id, minutes));
    }

    @GetMapping("/dashboard/summary")
    public ResponseEntity<DashboardSummaryDto> getDashboardSummary(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(workflowService.getDashboardSummary(principal));
    }
}
