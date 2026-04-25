package com.example.historicallearning.service;

import com.example.historicallearning.model.Comment;
import com.example.historicallearning.model.User;
import com.example.historicallearning.model.Post;
import com.example.historicallearning.dao.CommentRepository;
import com.example.historicallearning.dao.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@Service
public class CommentService {
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostService postService;
    
    @Autowired
    private UserRepository userRepository;

    // 创建评论
    public Comment createComment(Comment comment) {
        System.out.println("Creating comment for user ID: " + comment.getUserId());
        // 从User表中获取用户头像
        Optional<User> userOpt = userRepository.findById(comment.getUserId());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            System.out.println("Found user: " + user.getUsername() + ", Avatar: " + user.getAvatar());
            comment.setAuthorAvatar(user.getAvatar() != null ? user.getAvatar() : "");
            System.out.println("Set author avatar to: " + comment.getAuthorAvatar());
        } else {
            System.out.println("User not found for ID: " + comment.getUserId());
            comment.setAuthorAvatar("");
        }
        Comment savedComment = commentRepository.save(comment);
        // 增加帖子的评论数
        postService.incrementCommentCount(comment.getPostId());
        return savedComment;
    }

    // 删除评论
    public void deleteComment(Long id) {
        Optional<Comment> comment = commentRepository.findById(id);
        if (comment.isPresent()) {
            Long postId = comment.get().getPostId();
            commentRepository.deleteById(id);
            // 减少帖子的评论数
            postService.decrementCommentCount(postId);
        }
    }

    // 获取评论详情
    public Comment getCommentById(Long id) {
        Optional<Comment> comment = commentRepository.findById(id);
        return comment.orElse(null);
    }

    // 增加评论点赞数
    public void incrementLikeCount(Long id) {
        Optional<Comment> comment = commentRepository.findById(id);
        if (comment.isPresent()) {
            Comment updatedComment = comment.get();
            updatedComment.setLikeCount(updatedComment.getLikeCount() + 1);
            commentRepository.save(updatedComment);
        }
    }

    // 减少评论点赞数
    public void decrementLikeCount(Long id) {
        Optional<Comment> comment = commentRepository.findById(id);
        if (comment.isPresent()) {
            Comment updatedComment = comment.get();
            if (updatedComment.getLikeCount() > 0) {
                updatedComment.setLikeCount(updatedComment.getLikeCount() - 1);
                commentRepository.save(updatedComment);
            }
        }
    }

    // 根据帖子ID获取评论列表
    public List<Comment> getCommentsByPostId(Long postId) {
        // 获取所有评论
        List<Comment> allComments = commentRepository.findByPostIdOrderByCreateTimeDesc(postId);
        // 为每个评论填充作者头像
        for (Comment comment : allComments) {
            if (comment.getAuthorAvatar() == null || comment.getAuthorAvatar().isEmpty()) {
                // 从User表中获取作者头像
                Optional<User> userOpt = userRepository.findById(comment.getUserId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    comment.setAuthorAvatar(user.getAvatar() != null ? user.getAvatar() : "");
                } else {
                    comment.setAuthorAvatar("");
                }
            }
        }
        
        // 构建评论树
        Map<Long, Comment> commentMap = new HashMap<>();
        List<Comment> topLevelComments = new ArrayList<>();
        
        // 首先将所有评论放入map中
        for (Comment comment : allComments) {
            commentMap.put(comment.getId(), comment);
        }
        
        // 然后构建评论树
        for (Comment comment : allComments) {
            if (comment.getParentId() == null) {
                // 顶级评论
                topLevelComments.add(comment);
            } else {
                // 回复
                Comment parentComment = commentMap.get(comment.getParentId());
                if (parentComment != null) {
                    if (parentComment.getReplies() == null) {
                        parentComment.setReplies(new ArrayList<>());
                    }
                    parentComment.getReplies().add(comment);
                }
            }
        }
        
        // 对回复列表按创建时间降序排序
        for (Comment comment : topLevelComments) {
            sortReplies(comment);
        }
        
        return topLevelComments;
    }

    // 根据用户ID获取评论列表
    public List<Comment> getCommentsByUserId(Long userId) {
        List<Comment> comments = commentRepository.findByUser_Id(userId);
        // 为每个评论填充作者头像
        for (Comment comment : comments) {
            if (comment.getAuthorAvatar() == null || comment.getAuthorAvatar().isEmpty()) {
                // 从User表中获取作者头像
                Optional<User> userOpt = userRepository.findById(comment.getUserId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    comment.setAuthorAvatar(user.getAvatar() != null ? user.getAvatar() : "");
                } else {
                    comment.setAuthorAvatar("");
                }
            }
        }
        return comments;
    }
    
    // 获取所有评论
    public List<Comment> getAllComments() {
        List<Comment> comments = commentRepository.findAll();
        // 为每个评论填充作者头像和帖子标题
        for (Comment comment : comments) {
            if (comment.getAuthorAvatar() == null || comment.getAuthorAvatar().isEmpty()) {
                // 从User表中获取作者头像
                Optional<User> userOpt = userRepository.findById(comment.getUserId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    comment.setAuthorAvatar(user.getAvatar() != null ? user.getAvatar() : "");
                } else {
                    comment.setAuthorAvatar("");
                }
            }
            
            // 从Post表中获取帖子标题
            Post post = postService.getPostById(comment.getPostId());
            if (post != null) {
                // 为Comment添加一个临时字段来存储帖子标题
                comment.setPostTitle(post.getTitle());
            }
        }
        return comments;
    }
    
    // 递归地对回复列表按创建时间降序排序
    private void sortReplies(Comment comment) {
        if (comment.getReplies() != null && !comment.getReplies().isEmpty()) {
            // 对当前评论的回复列表排序
            comment.getReplies().sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
            // 递归地对每个回复的回复列表排序
            for (Comment reply : comment.getReplies()) {
                sortReplies(reply);
            }
        }
    }
}