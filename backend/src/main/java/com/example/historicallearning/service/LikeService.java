package com.example.historicallearning.service;

import com.example.historicallearning.model.Like;
import com.example.historicallearning.dao.LikeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LikeService {
    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private PostService postService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private LiteratureService literatureService;

    @Autowired
    private MediaResourceService mediaResourceService;

    public boolean like(Long userId, Long targetId, String targetType) {
        Optional<Like> existingLike = likeRepository.findByUserIdAndTargetIdAndTargetType(userId, targetId, targetType);
        if (existingLike.isPresent()) {
            return false;
        }

        Like like = new Like();
        like.setUserId(userId);
        like.setTargetId(targetId);
        like.setTargetType(targetType);
        likeRepository.save(like);

        if ("post".equals(targetType)) {
            postService.incrementLikeCount(targetId);
        } else if ("comment".equals(targetType)) {
            commentService.incrementLikeCount(targetId);
        } else if ("literature".equals(targetType)) {
            literatureService.incrementLikeCount(targetId);
        } else if ("media".equals(targetType)) {
            mediaResourceService.incrementLikeCount(targetId);
        }

        return true;
    }

    public boolean unlike(Long userId, Long targetId, String targetType) {
        Optional<Like> existingLike = likeRepository.findByUserIdAndTargetIdAndTargetType(userId, targetId, targetType);
        if (!existingLike.isPresent()) {
            return false;
        }

        likeRepository.delete(existingLike.get());

        if ("post".equals(targetType)) {
            postService.decrementLikeCount(targetId);
        } else if ("comment".equals(targetType)) {
            commentService.decrementLikeCount(targetId);
        } else if ("literature".equals(targetType)) {
            literatureService.decrementLikeCount(targetId);
        } else if ("media".equals(targetType)) {
            mediaResourceService.decrementLikeCount(targetId);
        }

        return true;
    }

    public boolean isLiked(Long userId, Long targetId, String targetType) {
        Optional<Like> existingLike = likeRepository.findByUserIdAndTargetIdAndTargetType(userId, targetId, targetType);
        return existingLike.isPresent();
    }

    public long getLikeCount(Long targetId, String targetType) {
        return likeRepository.countByTargetIdAndTargetType(targetId, targetType);
    }
}
