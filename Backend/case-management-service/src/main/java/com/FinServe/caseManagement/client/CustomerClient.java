package com.FinServe.caseManagement.client;

import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "customer-service")
public interface CustomerClient {

    @GetMapping("/api/customers/internal/employees")
    List<EmployeeSummary> getEmployeesByDepartment(@RequestParam(required = false) String department);

    @Data
    class EmployeeSummary {
        private Long employeeId;
        private Long userId;
        private String fullName;
        private String email;
        private String employeeCode;
        private String departmentName;
        private String role;
        private boolean active;
    }
}
