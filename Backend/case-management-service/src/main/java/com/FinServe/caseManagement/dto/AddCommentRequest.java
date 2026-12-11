package com.FinServe.caseManagement.dto;

import com.FinServe.caseManagement.enums.CommentVisibility;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddCommentRequest {
    @NotBlank(message = "Comment cannot be empty")
    private String comment;
    private CommentVisibility visibility = CommentVisibility.CUSTOMER_VISIBLE;
}
