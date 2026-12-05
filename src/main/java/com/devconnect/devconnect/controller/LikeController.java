package com.devconnect.devconnect.controller;

import com.devconnect.devconnect.dto.LikeStatusResponse;
import com.devconnect.devconnect.service.EventBroadcaster;
import com.devconnect.devconnect.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/posts/{postId}")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;
    private final EventBroadcaster broadcaster;

    @PostMapping("/like")
    public ResponseEntity<LikeStatusResponse> like(@PathVariable Long postId,
                                                   Authentication authentication) {
        LikeStatusResponse response = likeService.like(postId, authentication.getName());
        broadcaster.publish("like-changed", Map.of(
                "postId", postId,
                "likeCount", response.likeCount(),
                "action", "liked"));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/like")
    public LikeStatusResponse unlike(@PathVariable Long postId,
                                     Authentication authentication) {
        LikeStatusResponse response = likeService.unlike(postId, authentication.getName());
        broadcaster.publish("like-changed", Map.of(
                "postId", postId,
                "likeCount", response.likeCount(),
                "action", "unliked"));
        return response;
    }

    @GetMapping("/likes")
    public LikeStatusResponse status(@PathVariable Long postId,
                                     Authentication authentication) {
        return likeService.getStatus(postId, authentication.getName());
    }
}