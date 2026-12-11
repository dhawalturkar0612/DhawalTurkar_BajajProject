package com.FinServe.product.controller;

import com.FinServe.product.dto.CreateProductRequest;
import com.FinServe.product.dto.CustomerAccountDto;
import com.FinServe.product.entity.FinancialProduct;
import com.FinServe.product.entity.ProductType;
import com.FinServe.product.security.UserPrincipal;
import com.FinServe.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<FinancialProduct>> listProducts() {
        return ResponseEntity.ok(productService.listActiveProducts());
    }

    @GetMapping("/types")
    public ResponseEntity<List<ProductType>> listProductTypes() {
        return ResponseEntity.ok(productService.listProductTypes());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FinancialProduct> createProduct(@Valid @RequestBody CreateProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request));
    }

    @GetMapping("/accounts/me")
    public ResponseEntity<List<CustomerAccountDto>> myAccounts(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal.getCustomerId() == null) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(productService.getAccountsForCustomer(principal.getCustomerId()));
    }

    @PostMapping("/accounts/provision-demo")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<CustomerAccountDto>> provisionDemo(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(productService.provisionDemoAccounts(principal.getCustomerId()));
    }

    @GetMapping("/accounts/{id}")
    public ResponseEntity<CustomerAccountDto> getAccount(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(productService.getAccountWithOwnershipCheck(
                id, principal.getCustomerId(), principal.getRole()));
    }

    @GetMapping("/internal/accounts/{id}/validate-owner")
    public ResponseEntity<CustomerAccountDto> validateOwner(
            @PathVariable Long id,
            @RequestParam Long customerId) {
        return ResponseEntity.ok(productService.validateAccountOwnership(id, customerId));
    }
}
