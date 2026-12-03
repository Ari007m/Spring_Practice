package com.practice.notification.service;

import com.practice.notification.dto.*;
import com.practice.notification.entity.Notification;
import com.practice.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    public NotificationResponse create(CreateNotificationRequest request) {
        Notification saved = repository.save(new Notification(request.recipient(), request.message()));
        return toResponse(saved);
    }

    public List<NotificationResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(notification.getId(), notification.getRecipient(),
                notification.getMessage(), notification.getCreatedAt());
    }
}
