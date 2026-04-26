package com.example.historicallearning.service;

import com.example.historicallearning.dao.FollowRelationRepository;
import com.example.historicallearning.dao.UserRepository;
import com.example.historicallearning.model.FollowRelation;
import com.example.historicallearning.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class FollowService {
    @Autowired
    private FollowRelationRepository followRelationRepository;
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Map<String, Object> toggleFollow(Long followerId, Long followingId) {
        Map<String, Object> result = new HashMap<>();
        if (followerId.equals(followingId)) {
            result.put("isFollowing", false);
            result.put("followerCount", getFollowerCount(followingId));
            result.put("followingCount", getFollowingCount(followerId));
            return result;
        }
        Optional<FollowRelation> existing = followRelationRepository.findByFollowerIdAndFollowingId(followerId, followingId);
        if (existing.isPresent()) {
            followRelationRepository.deleteByFollowerIdAndFollowingId(followerId, followingId);
            result.put("isFollowing", false);
        } else {
            FollowRelation relation = new FollowRelation();
            relation.setFollowerId(followerId);
            relation.setFollowingId(followingId);
            followRelationRepository.save(relation);
            result.put("isFollowing", true);
        }
        result.put("followerCount", getFollowerCount(followingId));
        result.put("followingCount", getFollowingCount(followerId));
        return result;
    }

    public boolean isFollowing(Long followerId, Long followingId) {
        return followRelationRepository.existsByFollowerIdAndFollowingId(followerId, followingId);
    }

    public long getFollowingCount(Long userId) {
        return followRelationRepository.countByFollowerId(userId);
    }

    public long getFollowerCount(Long userId) {
        return followRelationRepository.countByFollowingId(userId);
    }

    public Map<String, Object> getFollowingList(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FollowRelation> pageResult = followRelationRepository.findByFollowerIdOrderByCreatedAtDesc(userId, pageable);
        List<Map<String, Object>> userList = new ArrayList<>();
        for (FollowRelation fr : pageResult.getContent()) {
            Optional<User> userOpt = userRepository.findById(fr.getFollowingId());
            if (userOpt.isPresent()) {
                userList.add(buildUserSummary(userOpt.get()));
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("content", userList);
        result.put("totalElements", pageResult.getTotalElements());
        result.put("totalPages", pageResult.getTotalPages());
        result.put("currentPage", page);
        return result;
    }

    public Map<String, Object> getFollowerList(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FollowRelation> pageResult = followRelationRepository.findByFollowingIdOrderByCreatedAtDesc(userId, pageable);
        List<Map<String, Object>> userList = new ArrayList<>();
        for (FollowRelation fr : pageResult.getContent()) {
            Optional<User> userOpt = userRepository.findById(fr.getFollowerId());
            if (userOpt.isPresent()) {
                userList.add(buildUserSummary(userOpt.get()));
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("content", userList);
        result.put("totalElements", pageResult.getTotalElements());
        result.put("totalPages", pageResult.getTotalPages());
        result.put("currentPage", page);
        return result;
    }

    private Map<String, Object> buildUserSummary(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("nickname", user.getNickname());
        map.put("avatar", user.getAvatar());
        map.put("bio", user.getBio());
        map.put("followingCount", getFollowingCount(user.getId()));
        map.put("followerCount", getFollowerCount(user.getId()));
        return map;
    }
}
