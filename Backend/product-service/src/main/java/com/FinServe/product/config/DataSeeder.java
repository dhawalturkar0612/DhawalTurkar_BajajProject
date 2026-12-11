package com.FinServe.product.config;

import com.FinServe.product.entity.CustomerAccount;
import com.FinServe.product.entity.FinancialProduct;
import com.FinServe.product.entity.ProductType;
import com.FinServe.product.repository.CustomerAccountRepository;
import com.FinServe.product.repository.FinancialProductRepository;
import com.FinServe.product.repository.ProductTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ProductTypeRepository productTypeRepository;
    private final FinancialProductRepository productRepository;
    private final CustomerAccountRepository accountRepository;

    @Override
    public void run(String... args) {
        ProductType loanType = ensureType("LOAN", "Loans");
        ProductType emiType = ensureType("EMI_CARD", "EMI Network Card");
        ProductType fdType = ensureType("FD", "Fixed Deposit");

        if (productRepository.count() == 0) {
            FinancialProduct personalLoan = productRepository.save(FinancialProduct.builder()
                    .productType(loanType)
                    .productName("Flexi Personal Loan")
                    .description("Synthetic personal loan for demo servicing and foreclosure queries")
                    .active(true)
                    .build());

            productRepository.save(FinancialProduct.builder()
                    .productType(loanType)
                    .productName("Consumer Durable Loan")
                    .description("Zero-cost EMI financing for electronics and appliances")
                    .active(true)
                    .build());

            FinancialProduct emiCard = productRepository.save(FinancialProduct.builder()
                    .productType(emiType)
                    .productName("Insta EMI Network Card")
                    .description("Digital pre-approved EMI card for partner stores")
                    .active(true)
                    .build());

            FinancialProduct fd = productRepository.save(FinancialProduct.builder()
                    .productType(fdType)
                    .productName("Cumulative Fixed Deposit")
                    .description("High-yield term deposit with flexible tenure")
                    .active(true)
                    .build());

            if (accountRepository.count() == 0) {
                accountRepository.save(CustomerAccount.builder()
                        .customerId(1L)
                        .product(personalLoan)
                        .syntheticAccountRef("DEMO-LOAN-1001")
                        .status("ACTIVE")
                        .principalOrLimit(new BigDecimal("250000.00"))
                        .outstandingOrBalance(new BigDecimal("142500.00"))
                        .build());

                accountRepository.save(CustomerAccount.builder()
                        .customerId(1L)
                        .product(emiCard)
                        .syntheticAccountRef("DEMO-EMICARD-2001")
                        .status("ACTIVE")
                        .principalOrLimit(new BigDecimal("150000.00"))
                        .outstandingOrBalance(new BigDecimal("32000.00"))
                        .build());

                accountRepository.save(CustomerAccount.builder()
                        .customerId(1L)
                        .product(fd)
                        .syntheticAccountRef("DEMO-FD-3001")
                        .status("ACTIVE")
                        .principalOrLimit(new BigDecimal("100000.00"))
                        .outstandingOrBalance(new BigDecimal("108200.00"))
                        .build());
            }
        }
    }

    private ProductType ensureType(String code, String name) {
        return productTypeRepository.findByCode(code)
                .orElseGet(() -> productTypeRepository.save(ProductType.builder().code(code).name(name).build()));
    }
}
