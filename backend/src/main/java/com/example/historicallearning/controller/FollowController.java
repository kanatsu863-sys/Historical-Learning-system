package com.example.historicallearning.controller;

import com.example.historicallearning.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/follow")
public class FollowController {
    @Autowired
    private FollowService followService;

    @PostMapping("/toggle")
    public ResponseEntity<Map<String, Object>> toggleFollow(@RequestBody Map<String, Long> body) {
        Long followerId = body.get("followerId");
        Long followingId = body.get("followingId");
        if (followerId == null || followingId == null) {
            return ResponseEntity.badRequest().build();
        }
        Map<String, Object> result = followService.toggleFollow(followerId, followingId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/check")
    public ResponseEntity<Map<String, Object>> checkFollow(@RequestParam Long followerId, @RequestParam Long followingId) {
        boolean isFollowing = followService.isFollowing(followerId, followingId);
        Map<String, Object> result = Map.of(
                "isFollowing", isFollowing,
                "followerCount", followService.getFollowerCount(followingId),
                "followingCount", followService.getFollowingCount(followerId)
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/following/{userId}")
    public ResponseEntity<Map<String, Object>> getFollowingList(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(followService.getFollowingList(userId, page, size));
    }

    @GetMapping("/followers/{userId}")
    public ResponseEntity<Map<String, Object>> getFollowerList(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(followService.getFollowerList(userId, page, size));
    }

    @GetMapping("/count/{userId}")
    public ResponseEntity<Map<String, Object>> getFollowCount(@PathVariable Long userId) {
        Map<String, Object> result = Map.of(
                "followingCount", followService.getFollowingCount(userId),
                "followerCount", followService.getFollowerCount(userId)
        );
        return ResponseEntity.ok(result);
    }
}
