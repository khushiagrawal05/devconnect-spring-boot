package com.devconnect.devconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequest(

        @NotBlank(message = "Content is required")
        @Size(max = 1000, message = "Comment must be at most 1000 characters")
        String content
) {}
