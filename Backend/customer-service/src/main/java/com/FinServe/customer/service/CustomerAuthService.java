package com.FinServe.customer.service;

import com.FinServe.customer.dto.*;
import com.FinServe.customer.entity.*;
import com.FinServe.customer.repository.*;
import com.FinServe.customer.security.JwtService;
import com.FinServe.customer.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerAuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail().toLowerCase())) {
            throw new IllegalStateException("Email is already registered");
        }

        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseThrow(() -> new IllegalStateException("Default customer role not initialized"));

        User user = userRepository.save(User.builder()
                .fullName(request.getFullName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(customerRole)
                .active(true)
                .build());

        String code = "CUST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Customer customer = customerRepository.save(Customer.builder()
                .user(user)
                .phoneMasked(request.getPhoneMasked() != null ? request.getPhoneMasked() : "******0000")
                .city(request.getCity() != null ? request.getCity() : "Pune")
                .customerCode(code)
                .build());

        UserPrincipal principal = new UserPrincipal(
                user.getId(), customer.getId(), null, user.getEmail(), user.getFullName(), customerRole.getName());
        String token = jwtService.generateToken(principal);

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .customerId(customer.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(customerRole.getName())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new SecurityException("Invalid email or password"));

        if (!user.isActive()) {
            throw new SecurityException("User account is inactive");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new SecurityException("Invalid email or password");
        }

        Long customerId = customerRepository.findByUserId(user.getId()).map(Customer::getId).orElse(null);
        Long employeeId = employeeRepository.findByUserId(user.getId()).map(Employee::getId).orElse(null);

        UserPrincipal principal = new UserPrincipal(
                user.getId(), customerId, employeeId, user.getEmail(), user.getFullName(), user.getRole().getName());
        String token = jwtService.generateToken(principal);

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .customerId(customerId)
                .employeeId(employeeId)
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().getName())
                .build();
    }

    public UserProfileDto getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return toProfileDto(user);
    }

    @Transactional
    public UserProfileDto updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setFullName(request.getFullName().trim());
        userRepository.save(user);

        customerRepository.findByUserId(userId).ifPresent(c -> {
            if (request.getPhoneMasked() != null) c.setPhoneMasked(request.getPhoneMasked());
            if (request.getCity() != null) c.setCity(request.getCity());
            customerRepository.save(c);
        });

        return toProfileDto(user);
    }

    public List<EmployeeDto> listEmployees(String departmentName) {
        List<Employee> list = (departmentName != null && !departmentName.isBlank())
                ? employeeRepository.findByDepartmentNameAndActiveTrue(departmentName)
                : employeeRepository.findByActiveTrue();
        return list.stream().map(this::toEmployeeDto).toList();
    }

    public List<UserProfileDto> listAllUsers() {
        return userRepository.findAll().stream().map(this::toProfileDto).toList();
    }

    @Transactional
    public UserProfileDto updateUserRole(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Invalid role: " + roleName));
        user.setRole(role);
        userRepository.save(user);

        if (!"ROLE_CUSTOMER".equals(roleName) && employeeRepository.findByUserId(userId).isEmpty()) {
            Department defaultDept = departmentRepository.findAll().stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException("No departments configured"));
            employeeRepository.save(Employee.builder()
                    .user(user)
                    .department(defaultDept)
                    .employeeCode("EMP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                    .active(true)
                    .build());
        }
        return toProfileDto(user);
    }

    public List<Department> listDepartments() {
        return departmentRepository.findAll();
    }

    private UserProfileDto toProfileDto(User user) {
        var customer = customerRepository.findByUserId(user.getId()).orElse(null);
        var employee = employeeRepository.findByUserId(user.getId()).orElse(null);
        return UserProfileDto.builder()
                .userId(user.getId())
                .customerId(customer != null ? customer.getId() : null)
                .employeeId(employee != null ? employee.getId() : null)
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().getName())
                .active(user.isActive())
                .phoneMasked(customer != null ? customer.getPhoneMasked() : null)
                .city(customer != null ? customer.getCity() : null)
                .customerCode(customer != null ? customer.getCustomerCode() : null)
                .employeeCode(employee != null ? employee.getEmployeeCode() : null)
                .departmentName(employee != null ? employee.getDepartment().getName() : null)
                .build();
    }

    private EmployeeDto toEmployeeDto(Employee emp) {
        return EmployeeDto.builder()
                .employeeId(emp.getId())
                .userId(emp.getUser().getId())
                .fullName(emp.getUser().getFullName())
                .email(emp.getUser().getEmail())
                .employeeCode(emp.getEmployeeCode())
                .departmentName(emp.getDepartment().getName())
                .role(emp.getUser().getRole().getName())
                .active(emp.isActive())
                .build();
    }
}
