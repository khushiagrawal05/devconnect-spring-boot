package com.devconnect.devconnect.service;

import com.devconnect.devconnect.dto.LikeStatusResponse;
import com.devconnect.devconnect.model.Post;
import com.devconnect.devconnect.model.PostLike;
import com.devconnect.devconnect.model.User;
import com.devconnect.devconnect.repository.PostLikeRepository;
import com.devconnect.devconnect.repository.PostRepository;
import com.devconnect.devconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Transactional
    public LikeStatusResponse like(Long postId, String email) {
        Post post = findPost(postId);
        User user = findUser(email);

        if (postLikeRepository.existsByUserIdAndPostId(user.getId(), postId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already liked this post");
        }

        PostLike like = new PostLike();
        like.setUser(user);
        like.setPost(post);
        postLikeRepository.save(like);

        return buildStatus(postId, user.getId());
    }

    @Transactional
    public LikeStatusResponse unlike(Long postId, String email) {
        findPost(postId);
        User user = findUser(email);

        PostLike like = postLikeRepository.findByUserIdAndPostId(user.getId(), postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "You have not liked this post"));

        postLikeRepository.delete(like);

        return buildStatus(postId, user.getId());
    }

    @Transactional(readOnly = true)
    public LikeStatusResponse getStatus(Long postId, String email) {
        findPost(postId);
        User user = findUser(email);

        return buildStatus(postId, user.getId());
    }

    private LikeStatusResponse buildStatus(Long postId, Long userId) {
        return new LikeStatusResponse(
                postLikeRepository.countByPostId(postId),
                postLikeRepository.existsByUserIdAndPostId(userId, postId)
        );
    }

    private Post findPost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Post not found"));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));
    }
}
