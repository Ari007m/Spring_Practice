package com.practice.notification.dto;

import java.time.LocalDateTime;

public record NotificationResponse(Long id, String recipient, String message, LocalDateTime createdAt) {}
