package com.FinServe.customer.config;

import com.FinServe.customer.entity.*;
import com.FinServe.customer.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Role customerRole = ensureRole("ROLE_CUSTOMER");
        Role agentRole = ensureRole("ROLE_AGENT");
        Role supervisorRole = ensureRole("ROLE_SUPERVISOR");
        Role adminRole = ensureRole("ROLE_ADMIN");

        Department loansDept = ensureDept("Loans Servicing", "Personal loans, consumer durable loans, and foreclosure requests");
        Department emiDept = ensureDept("EMI Card Operations", "Insta EMI Network Card limits, blocks, and EMI deductions");
        Department fdDept = ensureDept("Fixed Deposits Desk", "Fixed deposit interest certificates, renewals, and maturity");

        if (userRepository.count() == 0) {
            // Synthetic demo users (passwords hashed with BCrypt; replace in production)
            User custUser = userRepository.save(User.builder()
                    .fullName("Aarav Mehta (Demo Customer)")
                    .email("customer.demo@example.test")
                    .passwordHash(passwordEncoder.encode("Demo@1234"))
                    .role(customerRole)
                    .active(true)
                    .build());
            customerRepository.save(Customer.builder()
                    .user(custUser)
                    .phoneMasked("******4321")
                    .city("Pune")
                    .customerCode("CUST-DEMO-001")
                    .build());

            User agent1 = userRepository.save(User.builder()
                    .fullName("Priya Sharma (Demo Agent)")
                    .email("agent.demo@example.test")
                    .passwordHash(passwordEncoder.encode("Demo@1234"))
                    .role(agentRole)
                    .active(true)
                    .build());
            employeeRepository.save(Employee.builder()
                    .user(agent1)
                    .department(emiDept)
                    .employeeCode("EMP-AGT-001")
                    .active(true)
                    .build());

            User agent2 = userRepository.save(User.builder()
                    .fullName("Rohan Verma (Loans Agent)")
                    .email("agent.loans@example.test")
                    .passwordHash(passwordEncoder.encode("Demo@1234"))
                    .role(agentRole)
                    .active(true)
                    .build());
            employeeRepository.save(Employee.builder()
                    .user(agent2)
                    .department(loansDept)
                    .employeeCode("EMP-AGT-002")
                    .active(true)
                    .build());

            User agent3 = userRepository.save(User.builder()
                    .fullName("Neha Kulkarni (FD Agent)")
                    .email("agent.fd@example.test")
                    .passwordHash(passwordEncoder.encode("Demo@1234"))
                    .role(agentRole)
                    .active(true)
                    .build());
            employeeRepository.save(Employee.builder()
                    .user(agent3)
                    .department(fdDept)
                    .employeeCode("EMP-AGT-003")
                    .active(true)
                    .build());

            User supervisor = userRepository.save(User.builder()
                    .fullName("Vikram Nair (Demo Supervisor)")
                    .email("supervisor.demo@example.test")
                    .passwordHash(passwordEncoder.encode("Demo@1234"))
                    .role(supervisorRole)
                    .active(true)
                    .build());
            employeeRepository.save(Employee.builder()
                    .user(supervisor)
                    .department(loansDept)
                    .employeeCode("EMP-SUP-001")
                    .active(true)
                    .build());

            User admin = userRepository.save(User.builder()
                    .fullName("Ananya Iyer (Demo Admin)")
                    .email("admin.demo@example.test")
                    .passwordHash(passwordEncoder.encode("Demo@1234"))
                    .role(adminRole)
                    .active(true)
                    .build());
            employeeRepository.save(Employee.builder()
                    .user(admin)
                    .department(loansDept)
                    .employeeCode("EMP-ADM-001")
                    .active(true)
                    .build());
        }
    }

    private Role ensureRole(String name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
    }

    private Department ensureDept(String name, String description) {
        return departmentRepository.findByName(name)
                .orElseGet(() -> departmentRepository.save(Department.builder().name(name).description(description).build()));
    }
}
