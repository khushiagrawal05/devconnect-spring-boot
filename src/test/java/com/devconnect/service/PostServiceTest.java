package com.devconnect.devconnect.service;

import com.devconnect.devconnect.dto.PostRequest;
import com.devconnect.devconnect.dto.PostResponse;
import com.devconnect.devconnect.model.Post;
import com.devconnect.devconnect.model.User;
import com.devconnect.devconnect.repository.CommentRepository;
import com.devconnect.devconnect.repository.PostLikeRepository;
import com.devconnect.devconnect.repository.PostRepository;
import com.devconnect.devconnect.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private PostLikeRepository postLikeRepository;

    @InjectMocks
    private PostService postService;

    private User khushi() {
        User user = new User();
        user.setId(1L);
        user.setUsername("khushi");
        user.setEmail("khushi@example.com");
        return user;
    }

    private Post postOwnedBy(User owner) {
        Post post = new Post();
        post.setId(5L);
        post.setContent("old text");
        post.setUser(owner);
        return post;
    }

    private void assertStatus(Throwable error, int expectedStatus) {
        assertThat(error).isInstanceOf(ResponseStatusException.class);
        assertThat(((ResponseStatusException) error).getStatusCode().value())
                .isEqualTo(expectedStatus);
    }

    @Test
    void create_savesPostForLoggedInUser() {
        when(userRepository.findByEmail("khushi@example.com")).thenReturn(Optional.of(khushi()));
        when(postRepository.save(any(Post.class))).thenAnswer(call -> call.getArgument(0));

        PostResponse response = postService.create(
                "khushi@example.com", new PostRequest("My first post"));

        assertThat(response.content()).isEqualTo("My first post");
        assertThat(response.authorUsername()).isEqualTo("khushi");
    }

    @Test
    void update_byOwner_changesContent() {
        Post post = postOwnedBy(khushi());
        when(postRepository.findById(5L)).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenAnswer(call -> call.getArgument(0));

        PostResponse response = postService.update(
                5L, "khushi@example.com", new PostRequest("new text"));

        assertThat(response.content()).isEqualTo("new text");
    }

    @Test
    void update_byAnotherUser_throwsForbidden() {
        Post post = postOwnedBy(khushi());
        when(postRepository.findById(5L)).thenReturn(Optional.of(post));

        Throwable error = catchThrowable(() -> postService.update(
                5L, "rahul@example.com", new PostRequest("hacked")));

        assertStatus(error, 403);
        verify(postRepository, never()).save(any());
    }

    @Test
    void delete_byOwner_removesCommentsAndLikesBeforeThePost() {
        Post post = postOwnedBy(khushi());
        when(postRepository.findById(5L)).thenReturn(Optional.of(post));

        postService.delete(5L, "khushi@example.com");

        InOrder order = inOrder(commentRepository, postLikeRepository, postRepository);
        order.verify(commentRepository).deleteByPostId(5L);
        order.verify(postLikeRepository).deleteByPostId(5L);
        order.verify(postRepository).delete(post);
    }

    @Test
    void getById_missingPost_throwsNotFound() {
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        Throwable error = catchThrowable(() -> postService.getById(99L));

        assertStatus(error, 404);
    }
}