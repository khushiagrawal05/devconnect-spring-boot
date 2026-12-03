package com.devconnect.devconnect.dto;

import java.time.LocalDateTime;

public record PublicUserResponse(
        Long id,
        String username,
        String bio,
        LocalDateTime createdAt
) {}
