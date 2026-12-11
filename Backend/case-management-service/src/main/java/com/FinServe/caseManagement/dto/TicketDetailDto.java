package com.FinServe.caseManagement.dto;

import com.FinServe.caseManagement.entity.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketDetailDto {
    private ServiceRequest ticket;
    private List<TicketComment> comments;
    private List<TicketHistory> history;
    private CustomerFeedback feedback;
}
