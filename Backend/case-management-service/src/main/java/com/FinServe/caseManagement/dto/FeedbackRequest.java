package com.FinServe.caseManagement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class FeedbackRequest {
    @Min(1)
    @Max(5)
    private int rating;
    private String comments;
}
