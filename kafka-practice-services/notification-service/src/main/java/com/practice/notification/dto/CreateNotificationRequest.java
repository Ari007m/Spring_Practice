package com.practice.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateNotificationRequest(
        @NotBlank @Email String recipient,
        @NotBlank String message
) {}
