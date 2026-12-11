package com.FinServe.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateNotificationRequest {
    @NotNull
    private Long recipientId;
    private Long ticketId;
    private String ticketNumber;
    @NotBlank
    private String eventType;
    @NotBlank
    private String message;
}
