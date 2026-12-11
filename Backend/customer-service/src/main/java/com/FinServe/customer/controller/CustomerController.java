package com.FinServe.customer.controller;

import com.FinServe.customer.dto.*;
import com.FinServe.customer.entity.Department;
import com.FinServe.customer.security.UserPrincipal;
import com.FinServe.customer.service.CustomerAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerAuthService authService;

    @PostMapping("/auth/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(authService.getProfile(principal.getUserId()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileDto> updateMe(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(authService.updateProfile(principal.getUserId(), request));
    }

    @GetMapping("/employees")
    @PreAuthorize("hasAnyRole('AGENT','SUPERVISOR','ADMIN')")
    public ResponseEntity<List<EmployeeDto>> listEmployees(@RequestParam(required = false) String department) {
        return ResponseEntity.ok(authService.listEmployees(department));
    }

    @GetMapping("/departments")
    public ResponseEntity<List<Department>> listDepartments() {
        return ResponseEntity.ok(authService.listDepartments());
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserProfileDto>> listUsers() {
        return ResponseEntity.ok(authService.listAllUsers());
    }

    @PatchMapping("/users/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileDto> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody RoleUpdateRequest request) {
        return ResponseEntity.ok(authService.updateUserRole(id, request.getRoleName()));
    }

    @GetMapping("/internal/employees")
    public ResponseEntity<List<EmployeeDto>> internalEmployees(@RequestParam(required = false) String department) {
        return ResponseEntity.ok(authService.listEmployees(department));
    }
}
