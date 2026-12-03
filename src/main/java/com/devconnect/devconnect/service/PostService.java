package com.devconnect.devconnect.service;

import com.devconnect.devconnect.dto.PageResponse;
import com.devconnect.devconnect.dto.PostRequest;
import com.devconnect.devconnect.dto.PostResponse;
import com.devconnect.devconnect.model.Post;
import com.devconnect.devconnect.model.User;
import com.devconnect.devconnect.repository.CommentRepository;
import com.devconnect.devconnect.repository.PostLikeRepository;
import com.devconnect.devconnect.repository.PostRepository;
import com.devconnect.devconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;

    @Transactional
    public PostResponse create(String email, PostRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        Post post = new Post();
        post.setContent(request.content());
        post.setUser(user);

        return toResponse(postRepository.save(post));
    }

    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getFeed(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        Page<PostResponse> result = postRepository
                .findAllByOrderByCreatedAtDesc(PageRequest.of(safePage, safeSize))
                .map(this::toResponse);

        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public PostResponse getById(Long id) {
        return toResponse(findPost(id));
    }

    @Transactional
    public PostResponse update(Long id, String email, PostRequest request) {
        Post post = findPost(id);
        checkOwner(post, email);

        post.setContent(request.content());
        return toResponse(postRepository.save(post));
    }

    @Transactional
    public void delete(Long id, String email) {
        Post post = findPost(id);
        checkOwner(post, email);

        commentRepository.deleteByPostId(id);
        postLikeRepository.deleteByPostId(id);
        postRepository.delete(post);
    }

    private Post findPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Post not found"));
    }

    private void checkOwner(Post post, String email) {
        if (!post.getUser().getEmail().equals(email)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You can only change your own posts");
        }
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getContent(),
                post.getUser().getId(),
                post.getUser().getUsername(),
                post.getCreatedAt()
        );
    }
}