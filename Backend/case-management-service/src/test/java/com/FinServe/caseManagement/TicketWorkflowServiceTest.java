package com.FinServe.caseManagement;

import com.FinServe.caseManagement.enums.TicketPriority;
import com.FinServe.caseManagement.enums.TicketStatus;
import com.FinServe.caseManagement.repository.*;
import com.FinServe.caseManagement.service.TicketWorkflowService;
import com.FinServe.caseManagement.client.CustomerClient;
import com.FinServe.caseManagement.client.NotificationClient;
import com.FinServe.caseManagement.client.ProductClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketWorkflowServiceTest {

    @Mock private ServiceRequestRepository ticketRepository;
    @Mock private ServiceCategoryRepository categoryRepository;
    @Mock private SlaPolicyRepository slaPolicyRepository;
    @Mock private TicketAssignmentRepository assignmentRepository;
    @Mock private TicketCommentRepository commentRepository;
    @Mock private TicketHistoryRepository historyRepository;
    @Mock private EscalationRepository escalationRepository;
    @Mock private CustomerFeedbackRepository feedbackRepository;
    @Mock private CustomerClient customerClient;
    @Mock private ProductClient productClient;
    @Mock private NotificationClient notificationClient;

    @InjectMocks
    private TicketWorkflowService workflowService;

    @Test
    void validateTransition_validAgentResolve_succeeds() {
        assertDoesNotThrow(() ->
                workflowService.validateTransition(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, "Issue fixed", "ROLE_AGENT"));
    }

    @Test
    void validateTransition_resolveWithoutNote_throwsBadRequest() {
        assertThrows(IllegalArgumentException.class, () ->
                workflowService.validateTransition(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, "  ", "ROLE_AGENT"));
    }

    @Test
    void validateTransition_closedToOpen_throwsBadRequest() {
        assertThrows(IllegalArgumentException.class, () ->
                workflowService.validateTransition(TicketStatus.CLOSED, TicketStatus.OPEN, null, "ROLE_SUPERVISOR"));
    }

    @Test
    void resolveSlaMinutes_fallbackDefaults() {
        when(slaPolicyRepository.findByCategoryIdAndPriorityAndActiveTrue(1L, TicketPriority.CRITICAL))
                .thenReturn(Optional.empty());
        assertEquals(240, workflowService.resolveSlaMinutes(1L, TicketPriority.CRITICAL));
    }
}
