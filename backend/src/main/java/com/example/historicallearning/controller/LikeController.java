package com.example.historicallearning.controller;

import com.example.historicallearning.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/likes")
public class LikeController {
    @Autowired
    private LikeService likeService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> like(@RequestBody Map<String, Object> request) {
        Long userId = Long.parseLong(request.get("userId").toString());
        Long targetId = Long.parseLong(request.get("targetId").toString());
        String targetType = request.get("targetType").toString();

        Map<String, Object> result = new HashMap<>();
        boolean success = likeService.like(userId, targetId, targetType);
        result.put("success", success);
        result.put("isLiked", true);
        result.put("likeCount", likeService.getLikeCount(targetId, targetType));
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @DeleteMapping
    public ResponseEntity<Map<String, Object>> unlike(@RequestParam Long userId, @RequestParam Long targetId, @RequestParam String targetType) {
        boolean success = likeService.unlike(userId, targetId, targetType);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("isLiked", false);
        result.put("likeCount", likeService.getLikeCount(targetId, targetType));
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/check")
    public Map<String, Boolean> checkLike(@RequestParam Long userId, @RequestParam Long targetId, @RequestParam String targetType) {
        boolean isLiked = likeService.isLiked(userId, targetId, targetType);
        return Map.of("isLiked", isLiked);
    }

    @GetMapping("/count")
    public Map<String, Long> getLikeCount(@RequestParam Long targetId, @RequestParam String targetType) {
        long count = likeService.getLikeCount(targetId, targetType);
        return Map.of("count", count);
    }

    @PostMapping("/toggle")
    public ResponseEntity<Map<String, Object>> toggleLike(@RequestBody Map<String, Object> request) {
        Long userId = Long.parseLong(request.get("userId").toString());
        Long targetId = Long.parseLong(request.get("targetId").toString());
        String targetType = request.get("targetType").toString();

        Map<String, Object> result = new HashMap<>();
        if (likeService.isLiked(userId, targetId, targetType)) {
            likeService.unlike(userId, targetId, targetType);
            result.put("isLiked", false);
        } else {
            likeService.like(userId, targetId, targetType);
            result.put("isLiked", true);
        }
        result.put("likeCount", likeService.getLikeCount(targetId, targetType));
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
