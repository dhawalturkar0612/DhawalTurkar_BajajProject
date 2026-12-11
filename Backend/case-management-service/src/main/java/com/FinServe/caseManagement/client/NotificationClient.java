package com.FinServe.caseManagement.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface NotificationClient {

    @PostMapping("/api/notifications/internal")
    void sendNotification(@RequestBody NotificationPayload payload);

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class NotificationPayload {
        private Long recipientId;
        private Long ticketId;
        private String ticketNumber;
        private String eventType;
        private String message;
    }
}
