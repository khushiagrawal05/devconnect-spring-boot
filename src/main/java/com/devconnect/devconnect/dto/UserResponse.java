package com.devconnect.devconnect.dto;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String email,
        String bio,
        LocalDateTime createdAt
) {}