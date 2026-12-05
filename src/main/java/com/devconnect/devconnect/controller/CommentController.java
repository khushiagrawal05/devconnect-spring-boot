package com.devconnect.devconnect.controller;

import com.devconnect.devconnect.dto.CommentRequest;
import com.devconnect.devconnect.dto.CommentResponse;
import com.devconnect.devconnect.dto.PageResponse;
import com.devconnect.devconnect.service.CommentService;
import com.devconnect.devconnect.service.EventBroadcaster;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final EventBroadcaster broadcaster;

    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<CommentResponse> create(@PathVariable Long postId,
                                                  Authentication authentication,
                                                  @Valid @RequestBody CommentRequest request) {
        CommentResponse response = commentService.create(postId, authentication.getName(), request);
        broadcaster.publish("comment-created", response);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/posts/{postId}/comments")
    public PageResponse<CommentResponse> list(@PathVariable Long postId,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return commentService.list(postId, page, size);
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       Authentication authentication) {
        commentService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}