package com.devconnect.devconnect.dto;

import java.time.LocalDateTime;

public record PostResponse(
        Long id,
        String content,
        Long authorId,
        String authorUsername,
        LocalDateTime createdAt
) {}
