package com.devconnect.devconnect.dto;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        String content,
        Long postId,
        Long authorId,
        String authorUsername,
        LocalDateTime createdAt
) {}