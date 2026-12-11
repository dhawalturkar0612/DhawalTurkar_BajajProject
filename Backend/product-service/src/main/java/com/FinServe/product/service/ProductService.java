package com.FinServe.product.service;

import com.FinServe.product.dto.CreateProductRequest;
import com.FinServe.product.dto.CustomerAccountDto;
import com.FinServe.product.entity.CustomerAccount;
import com.FinServe.product.entity.FinancialProduct;
import com.FinServe.product.entity.ProductType;
import com.FinServe.product.repository.CustomerAccountRepository;
import com.FinServe.product.repository.FinancialProductRepository;
import com.FinServe.product.repository.ProductTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductTypeRepository productTypeRepository;
    private final FinancialProductRepository productRepository;
    private final CustomerAccountRepository accountRepository;

    public List<FinancialProduct> listActiveProducts() {
        return productRepository.findByActiveTrue();
    }

    public List<ProductType> listProductTypes() {
        return productTypeRepository.findAll();
    }

    @Transactional
    public FinancialProduct createProduct(CreateProductRequest req) {
        ProductType type = productTypeRepository.findById(req.getProductTypeId())
                .orElseThrow(() -> new IllegalArgumentException("Product type not found"));
        return productRepository.save(FinancialProduct.builder()
                .productType(type)
                .productName(req.getProductName().trim())
                .description(req.getDescription())
                .active(true)
                .build());
    }

    public List<CustomerAccountDto> getAccountsForCustomer(Long customerId) {
        return accountRepository.findByCustomerId(customerId).stream().map(this::toDto).toList();
    }

    public CustomerAccountDto getAccountWithOwnershipCheck(Long accountId, Long customerId, String role) {
        CustomerAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        if ("ROLE_CUSTOMER".equals(role) && !account.getCustomerId().equals(customerId)) {
            throw new SecurityException("You are not authorized to access this account");
        }
        return toDto(account);
    }

    public CustomerAccountDto validateAccountOwnership(Long accountId, Long customerId) {
        CustomerAccount account = accountRepository.findByIdAndCustomerId(accountId, customerId)
                .orElseThrow(() -> new SecurityException("Account does not belong to the authenticated customer"));
        return toDto(account);
    }

    @Transactional
    public List<CustomerAccountDto> provisionDemoAccounts(Long customerId) {
        List<CustomerAccount> existing = accountRepository.findByCustomerId(customerId);
        if (!existing.isEmpty()) {
            return existing.stream().map(this::toDto).toList();
        }
        List<FinancialProduct> products = productRepository.findByActiveTrue();
        if (products.isEmpty()) {
            return List.of();
        }
        String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        List<CustomerAccount> created = new java.util.ArrayList<>();
        for (int i = 0; i < Math.min(products.size(), 3); i++) {
            FinancialProduct p = products.get(i);
            created.add(accountRepository.save(CustomerAccount.builder()
                    .customerId(customerId)
                    .product(p)
                    .syntheticAccountRef("FS-" + p.getProductType().getCode() + "-" + suffix + "-" + (i + 1))
                    .status("ACTIVE")
                    .principalOrLimit(new BigDecimal("150000.00"))
                    .outstandingOrBalance(new BigDecimal("45000.00"))
                    .build()));
        }
        return created.stream().map(this::toDto).toList();
    }

    private CustomerAccountDto toDto(CustomerAccount acc) {
        return CustomerAccountDto.builder()
                .id(acc.getId())
                .customerId(acc.getCustomerId())
                .productId(acc.getProduct().getId())
                .productName(acc.getProduct().getProductName())
                .productTypeCode(acc.getProduct().getProductType().getCode())
                .productTypeName(acc.getProduct().getProductType().getName())
                .syntheticAccountRef(acc.getSyntheticAccountRef())
                .status(acc.getStatus())
                .principalOrLimit(acc.getPrincipalOrLimit())
                .outstandingOrBalance(acc.getOutstandingOrBalance())
                .build();
    }
}
