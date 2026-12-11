package com.FinServe.caseManagement.client;

import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service")
public interface ProductClient {

    @GetMapping("/api/products/internal/accounts/{id}/validate-owner")
    AccountSummary validateAccountOwnership(@PathVariable("id") Long accountId, @RequestParam("customerId") Long customerId);

    @Data
    class AccountSummary {
        private Long id;
        private Long customerId;
        private String productName;
        private String productTypeCode;
        private String syntheticAccountRef;
        private String status;
    }
}
