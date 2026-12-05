package com.devconnect.devconnect.controller;

import com.devconnect.devconnect.dto.PageResponse;
import com.devconnect.devconnect.dto.PostRequest;
import com.devconnect.devconnect.dto.PostResponse;
import com.devconnect.devconnect.service.EventBroadcaster;
import com.devconnect.devconnect.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final EventBroadcaster broadcaster;

    @PostMapping
    public ResponseEntity<PostResponse> create(Authentication authentication,
                                               @Valid @RequestBody PostRequest request) {
        PostResponse response = postService.create(authentication.getName(), request);
        broadcaster.publish("post-created", response);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public PageResponse<PostResponse> feed(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return postService.getFeed(page, size);
    }

    @GetMapping("/{id}")
    public PostResponse getOne(@PathVariable Long id) {
        return postService.getById(id);
    }

    @PutMapping("/{id}")
    public PostResponse update(@PathVariable Long id,
                               Authentication authentication,
                               @Valid @RequestBody PostRequest request) {
        return postService.update(id, authentication.getName(), request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       Authentication authentication) {
        postService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
