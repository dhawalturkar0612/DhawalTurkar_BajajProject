package com.FinServe.caseManagement.dto;

import com.FinServe.caseManagement.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusRequest {
    @NotNull(message = "New status is required")
    private TicketStatus status;
    private String reason;
    private String resolutionNote;
}
