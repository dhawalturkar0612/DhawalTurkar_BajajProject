package com.FinServe.customer;

import com.FinServe.customer.dto.LoginRequest;
import com.FinServe.customer.dto.RegisterRequest;
import com.FinServe.customer.entity.Customer;
import com.FinServe.customer.entity.Role;
import com.FinServe.customer.entity.User;
import com.FinServe.customer.repository.*;
import com.FinServe.customer.security.JwtService;
import com.FinServe.customer.service.CustomerAuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerAuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;

    @InjectMocks
    private CustomerAuthService authService;

    @Test
    void register_success_returnsToken() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Test User");
        req.setEmail("test@example.test");
        req.setPassword("Secret@123");

        Role role = Role.builder().id(1L).name("ROLE_CUSTOMER").build();
        User savedUser = User.builder().id(10L).fullName("Test User").email("test@example.test").role(role).active(true).build();
        Customer savedCust = Customer.builder().id(20L).user(savedUser).customerCode("CUST-TEST").build();

        when(userRepository.existsByEmail("test@example.test")).thenReturn(false);
        when(roleRepository.findByName("ROLE_CUSTOMER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("Secret@123")).thenReturn("hashed");
        when(userRepository.save(any())).thenReturn(savedUser);
        when(customerRepository.save(any())).thenReturn(savedCust);
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        var resp = authService.register(req);
        assertEquals("jwt-token", resp.getToken());
        assertEquals("ROLE_CUSTOMER", resp.getRole());
        assertEquals(20L, resp.getCustomerId());
    }

    @Test
    void register_duplicateEmail_throwsConflict() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Test User");
        req.setEmail("dup@example.test");
        req.setPassword("Secret@123");

        when(userRepository.existsByEmail("dup@example.test")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> authService.register(req));
    }

    @Test
    void login_wrongPassword_throwsSecurityException() {
        LoginRequest req = new LoginRequest();
        req.setEmail("user@example.test");
        req.setPassword("wrong");

        Role role = Role.builder().id(1L).name("ROLE_CUSTOMER").build();
        User user = User.builder().id(1L).email("user@example.test").passwordHash("hashed").role(role).active(true).build();

        when(userRepository.findByEmail("user@example.test")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThrows(SecurityException.class, () -> authService.login(req));
    }
}
