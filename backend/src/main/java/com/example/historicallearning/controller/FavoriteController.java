package com.example.historicallearning.controller;

import com.example.historicallearning.model.Favorite;
import com.example.historicallearning.model.Literature;
import com.example.historicallearning.model.MediaResource;
import com.example.historicallearning.service.FavoriteService;
import com.example.historicallearning.service.LiteratureService;
import com.example.historicallearning.service.MediaResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private LiteratureService literatureService;

    @Autowired
    private MediaResourceService mediaResourceService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> toggleFavorite(@RequestBody Map<String, Object> request) {
        Long userId = Long.parseLong(request.get("userId").toString());
        Long targetId = Long.parseLong(request.get("targetId").toString());
        String targetType = request.get("targetType").toString();
        Map<String, Object> result = favoriteService.toggleFavorite(userId, targetId, targetType);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Boolean>> addFavorite(@RequestBody Map<String, Object> request) {
        Long userId = Long.parseLong(request.get("userId").toString());
        Long targetId = Long.parseLong(request.get("targetId").toString());
        String targetType = request.get("targetType").toString();
        boolean result = favoriteService.addFavorite(userId, targetId, targetType);
        return new ResponseEntity<>(Map.of("success", result), HttpStatus.OK);
    }

    @DeleteMapping
    public ResponseEntity<Map<String, Boolean>> removeFavorite(@RequestParam Long userId, @RequestParam Long targetId, @RequestParam String targetType) {
        boolean result = favoriteService.removeFavorite(userId, targetId, targetType);
        return new ResponseEntity<>(Map.of("success", result), HttpStatus.OK);
    }

    @GetMapping("/check")
    public ResponseEntity<Map<String, Boolean>> checkFavorite(@RequestParam Long userId, @RequestParam Long targetId, @RequestParam String targetType) {
        boolean isFavorited = favoriteService.isFavorited(userId, targetId, targetType);
        return new ResponseEntity<>(Map.of("isFavorited", isFavorited), HttpStatus.OK);
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getFavoriteCount(@RequestParam Long targetId, @RequestParam String targetType) {
        long count = favoriteService.getFavoriteCount(targetId, targetType);
        return new ResponseEntity<>(Map.of("count", count), HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Map<String, Object>>> getUserFavorites(@PathVariable Long userId) {
        List<Favorite> favorites = favoriteService.getUserFavorites(userId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Favorite fav : favorites) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", fav.getId());
            item.put("targetId", fav.getTargetId());
            item.put("targetType", fav.getTargetType());
            item.put("createTime", fav.getCreateTime());

            if ("literature".equals(fav.getTargetType())) {
                Optional<Literature> lit = literatureService.findLiteratureById(fav.getTargetId());
                if (lit.isPresent()) {
                    item.put("title", lit.get().getTitle());
                    item.put("description", lit.get().getDescription());
                    item.put("coverUrl", null);
                    item.put("category", lit.get().getCategory());
                    item.put("author", lit.get().getAuthor());
                    item.put("period", lit.get().getPeriod());
                }
            } else if ("media".equals(fav.getTargetType())) {
                Optional<MediaResource> media = mediaResourceRepository_findById(fav.getTargetId());
                if (media != null && media.isPresent()) {
                    MediaResource m = media.get();
                    item.put("title", m.getTitle());
                    item.put("description", m.getDescription());
                    item.put("coverUrl", m.getCoverUrl());
                    item.put("category", m.getCategory());
                    item.put("mediaType", m.getMediaType());
                    item.put("duration", m.getDuration());
                }
            }
            result.add(item);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}/type/{targetType}")
    public ResponseEntity<List<Map<String, Object>>> getUserFavoritesByType(@PathVariable Long userId, @PathVariable String targetType) {
        List<Favorite> favorites = favoriteService.getUserFavoritesByType(userId, targetType);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Favorite fav : favorites) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", fav.getId());
            item.put("targetId", fav.getTargetId());
            item.put("targetType", fav.getTargetType());
            item.put("createTime", fav.getCreateTime());

            if ("literature".equals(fav.getTargetType())) {
                Optional<Literature> lit = literatureService.findLiteratureById(fav.getTargetId());
                if (lit.isPresent()) {
                    item.put("title", lit.get().getTitle());
                    item.put("description", lit.get().getDescription());
                    item.put("coverUrl", null);
                    item.put("category", lit.get().getCategory());
                    item.put("author", lit.get().getAuthor());
                    item.put("period", lit.get().getPeriod());
                }
            } else if ("media".equals(fav.getTargetType())) {
                Optional<MediaResource> media = mediaResourceRepository_findById(fav.getTargetId());
                if (media != null && media.isPresent()) {
                    MediaResource m = media.get();
                    item.put("title", m.getTitle());
                    item.put("description", m.getDescription());
                    item.put("coverUrl", m.getCoverUrl());
                    item.put("category", m.getCategory());
                    item.put("mediaType", m.getMediaType());
                    item.put("duration", m.getDuration());
                }
            }
            result.add(item);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    private Optional<MediaResource> mediaResourceRepository_findById(Long id) {
        return mediaResourceService.findMediaResourceById(id);
    }
}
