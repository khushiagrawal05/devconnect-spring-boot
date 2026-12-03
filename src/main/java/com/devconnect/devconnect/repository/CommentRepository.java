package com.devconnect.devconnect.repository;

import com.devconnect.devconnect.model.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @EntityGraph(attributePaths = {"user"})
    Page<Comment> findByPostIdOrderByCreatedAtAsc(Long postId, Pageable pageable);

    void deleteByPostId(Long postId);
}
