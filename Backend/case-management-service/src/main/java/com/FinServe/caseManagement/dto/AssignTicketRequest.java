package com.FinServe.caseManagement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignTicketRequest {
    @NotNull(message = "Employee ID is required")
    private Long employeeId;
    private String agentName;
    private Long agentUserId;
}
