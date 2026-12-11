package com.FinServe.notification.service;

import com.FinServe.notification.dto.CreateNotificationRequest;
import com.FinServe.notification.entity.Notification;
import com.FinServe.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;

    public List<Notification> getForUser(Long userId) {
        return repository.findByRecipientIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Notification create(CreateNotificationRequest req) {
        return repository.save(Notification.builder()
                .recipientId(req.getRecipientId())
                .ticketId(req.getTicketId())
                .ticketNumber(req.getTicketNumber())
                .eventType(req.getEventType())
                .message(req.getMessage())
                .read(false)
                .build());
    }

    @Transactional
    public Notification markRead(Long id, Long userId) {
        Notification notification = repository.findByIdAndRecipientId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        notification.setRead(true);
        notification.setReadAt(Instant.now());
        return repository.save(notification);
    }

    @Transactional
    public void markAllRead(Long userId) {
        List<Notification> list = repository.findByRecipientIdOrderByCreatedAtDesc(userId);
        Instant now = Instant.now();
        list.stream().filter(n -> !n.isRead()).forEach(n -> {
            n.setRead(true);
            n.setReadAt(now);
        });
        repository.saveAll(list);
    }
}
