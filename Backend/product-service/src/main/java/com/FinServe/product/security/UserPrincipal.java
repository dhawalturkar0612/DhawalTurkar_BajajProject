package com.FinServe.product.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserPrincipal {
    private final Long userId;
    private final Long customerId;
    private final Long employeeId;
    private final String email;
    private final String role;
}
