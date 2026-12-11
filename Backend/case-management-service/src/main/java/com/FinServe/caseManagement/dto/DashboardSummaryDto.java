package com.FinServe.caseManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryDto {
    private long totalTickets;
    private long openBacklog;
    private long inProgress;
    private long resolved;
    private long slaBreached;
    private double avgResolutionHours;
    private double csatAverage;
    private long csatResponses;
}
