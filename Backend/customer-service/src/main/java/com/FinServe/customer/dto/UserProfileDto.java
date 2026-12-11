package com.FinServe.customer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {
    private Long userId;
    private Long customerId;
    private Long employeeId;
    private String fullName;
    private String email;
    private String role;
    private boolean active;
    private String phoneMasked;
    private String city;
    private String customerCode;
    private String employeeCode;
    private String departmentName;
}
