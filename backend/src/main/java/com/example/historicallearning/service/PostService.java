package com.example.historicallearning.service;

import com.example.historicallearning.model.Post;
import com.example.historicallearning.model.User;
import com.example.historicallearning.dao.PostRepository;
import com.example.historicallearning.dao.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {
    @Autowired
    private PostRepository postRepository;
    
    @Autowired
    private UserRepository userRepository;

    // 创建帖子
    public Post createPost(Post post) {
        return postRepository.save(post);
    }

    // 更新帖子
    public Post updatePost(Long id, Post post) {
        Optional<Post> existingPost = postRepository.findById(id);
        if (existingPost.isPresent()) {
            Post updatedPost = existingPost.get();
            updatedPost.setTitle(post.getTitle());
            updatedPost.setContent(post.getContent());
            updatedPost.setCategory(post.getCategory());
            updatedPost.setUpdateTime(new Date());
            return postRepository.save(updatedPost);
        }
        return null;
    }

    // 删除帖子
    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }

    // 获取帖子详情
    public Post getPostById(Long id) {
        Optional<Post> post = postRepository.findById(id);
        if (post.isPresent()) {
            Post p = post.get();
            // 为帖子填充作者头像
            if (p.getAuthorAvatar() == null || p.getAuthorAvatar().isEmpty()) {
                // 从User表中获取作者头像
                Optional<User> userOpt = userRepository.findById(p.getAuthorId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    p.setAuthorAvatar(user.getAvatar());
                }
            }
            return p;
        }
        return null;
    }

    // 增加浏览量
    public void incrementViewCount(Long id) {
        Optional<Post> post = postRepository.findById(id);
        if (post.isPresent()) {
            Post updatedPost = post.get();
            updatedPost.setViewCount(updatedPost.getViewCount() + 1);
            postRepository.save(updatedPost);
        }
    }

    // 增加评论数
    public void incrementCommentCount(Long id) {
        Optional<Post> post = postRepository.findById(id);
        if (post.isPresent()) {
            Post updatedPost = post.get();
            updatedPost.setCommentCount(updatedPost.getCommentCount() + 1);
            postRepository.save(updatedPost);
        }
    }

    // 减少评论数
    public void decrementCommentCount(Long id) {
        Optional<Post> post = postRepository.findById(id);
        if (post.isPresent()) {
            Post updatedPost = post.get();
            if (updatedPost.getCommentCount() > 0) {
                updatedPost.setCommentCount(updatedPost.getCommentCount() - 1);
                postRepository.save(updatedPost);
            }
        }
    }

    // 增加点赞数
    public void incrementLikeCount(Long id) {
        Optional<Post> post = postRepository.findById(id);
        if (post.isPresent()) {
            Post updatedPost = post.get();
            updatedPost.setLikeCount(updatedPost.getLikeCount() + 1);
            postRepository.save(updatedPost);
        }
    }

    // 减少点赞数
    public void decrementLikeCount(Long id) {
        Optional<Post> post = postRepository.findById(id);
        if (post.isPresent()) {
            Post updatedPost = post.get();
            if (updatedPost.getLikeCount() > 0) {
                updatedPost.setLikeCount(updatedPost.getLikeCount() - 1);
                postRepository.save(updatedPost);
            }
        }
    }

    // 获取所有帖子（按创建时间倒序）
    public List<Post> getAllPosts() {
        List<Post> posts = postRepository.findAllByOrderByCreateTimeDesc();
        // 为每个帖子填充作者头像
        for (Post post : posts) {
            System.out.println("Post ID: " + post.getId() + ", Author ID: " + post.getAuthorId() + ", Author Name: " + post.getAuthorName());
            if (post.getAuthorAvatar() == null || post.getAuthorAvatar().isEmpty()) {
                // 从User表中获取作者头像
                System.out.println("Fetching user with ID: " + post.getAuthorId());
                Optional<User> userOpt = userRepository.findById(post.getAuthorId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    System.out.println("User found: " + user.getUsername() + ", Avatar: " + user.getAvatar());
                    post.setAuthorAvatar(user.getAvatar() != null ? user.getAvatar() : "");
                    System.out.println("Set author avatar to: " + post.getAuthorAvatar());
                } else {
                    System.out.println("User not found for ID: " + post.getAuthorId());
                    post.setAuthorAvatar("");
                }
            } else {
                System.out.println("Author avatar already set: " + post.getAuthorAvatar());
            }
        }
        return posts;
    }

    // 根据分类获取帖子
    public List<Post> getPostsByCategory(String category) {
        List<Post> posts = postRepository.findByCategory(category);
        // 为每个帖子填充作者头像
        for (Post post : posts) {
            if (post.getAuthorAvatar() == null || post.getAuthorAvatar().isEmpty()) {
                // 从User表中获取作者头像
                Optional<User> userOpt = userRepository.findById(post.getAuthorId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    post.setAuthorAvatar(user.getAvatar() != null ? user.getAvatar() : "");
                } else {
                    post.setAuthorAvatar("");
                }
            }
        }
        return posts;
    }

    // 根据作者ID获取帖子
    public List<Post> getPostsByAuthorId(Long authorId) {
        List<Post> posts = postRepository.findByUser_Id(authorId);
        // 为每个帖子填充作者头像
        for (Post post : posts) {
            if (post.getAuthorAvatar() == null || post.getAuthorAvatar().isEmpty()) {
                // 从User表中获取作者头像
                Optional<User> userOpt = userRepository.findById(post.getAuthorId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    post.setAuthorAvatar(user.getAvatar() != null ? user.getAvatar() : "");
                } else {
                    post.setAuthorAvatar("");
                }
            }
        }
        return posts;
    }

    // 按浏览量获取热门帖子
    public List<Post> getHotPostsByViewCount() {
        List<Post> posts = postRepository.findAllByOrderByViewCountDesc();
        // 为每个帖子填充作者头像
        for (Post post : posts) {
            if (post.getAuthorAvatar() == null || post.getAuthorAvatar().isEmpty()) {
                // 从User表中获取作者头像
                Optional<User> userOpt = userRepository.findById(post.getAuthorId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    post.setAuthorAvatar(user.getAvatar() != null ? user.getAvatar() : "");
                } else {
                    post.setAuthorAvatar("");
                }
            }
        }
        return posts;
    }

    // 按评论数获取热门帖子
    public List<Post> getHotPostsByCommentCount() {
        List<Post> posts = postRepository.findAllByOrderByCommentCountDesc();
        // 为每个帖子填充作者头像
        for (Post post : posts) {
            if (post.getAuthorAvatar() == null || post.getAuthorAvatar().isEmpty()) {
                // 从User表中获取作者头像
                Optional<User> userOpt = userRepository.findById(post.getAuthorId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    post.setAuthorAvatar(user.getAvatar() != null ? user.getAvatar() : "");
                } else {
                    post.setAuthorAvatar("");
                }
            }
        }
        return posts;
    }

    // 按点赞数获取热门帖子
    public List<Post> getHotPostsByLikeCount() {
        List<Post> posts = postRepository.findAllByOrderByLikeCountDesc();
        // 为每个帖子填充作者头像
        for (Post post : posts) {
            if (post.getAuthorAvatar() == null || post.getAuthorAvatar().isEmpty()) {
                // 从User表中获取作者头像
                Optional<User> userOpt = userRepository.findById(post.getAuthorId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    post.setAuthorAvatar(user.getAvatar() != null ? user.getAvatar() : "");
                } else {
                    post.setAuthorAvatar("");
                }
            }
        }
        return posts;
    }

    // 搜索帖子
    public List<Post> searchPosts(String keyword) {
        List<Post> posts = postRepository.findByTitleContainingOrContentContaining(keyword, keyword);
        // 为每个帖子填充作者头像
        for (Post post : posts) {
            if (post.getAuthorAvatar() == null || post.getAuthorAvatar().isEmpty()) {
                // 从User表中获取作者头像
                Optional<User> userOpt = userRepository.findById(post.getAuthorId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    post.setAuthorAvatar(user.getAvatar() != null ? user.getAvatar() : "");
                } else {
                    post.setAuthorAvatar("");
                }
            }
        }
        return posts;
    }
}