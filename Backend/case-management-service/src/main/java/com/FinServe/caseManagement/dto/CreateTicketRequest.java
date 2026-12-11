package com.FinServe.caseManagement.dto;

import com.FinServe.caseManagement.enums.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateTicketRequest {
    @NotNull(message = "Account ID is required")
    private Long accountId;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotBlank(message = "Subject is required")
    @Size(min = 4, max = 200)
    private String subject;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 4000)
    private String description;

    @NotNull(message = "Priority is required")
    private TicketPriority priority;
}
