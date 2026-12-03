package com.devconnect.devconnect.dto;

public record LikeStatusResponse(
        long likeCount,
        boolean likedByMe
) {}
