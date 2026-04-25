package com.example.historicallearning.dao;

import com.example.historicallearning.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByUser_Id(Long userId);
    List<Post> findByCategory(String category);
    List<Post> findByTitleContainingOrContentContaining(String title, String content);
    List<Post> findAllByOrderByCreateTimeDesc();
    List<Post> findAllByOrderByCommentCountDesc();
    List<Post> findAllByOrderByLikeCountDesc();
    List<Post> findAllByOrderByViewCountDesc();
}
