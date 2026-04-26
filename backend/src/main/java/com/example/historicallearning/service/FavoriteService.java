package com.example.historicallearning.service;

import com.example.historicallearning.dao.FavoriteRepository;
import com.example.historicallearning.model.Favorite;
import com.example.historicallearning.model.Literature;
import com.example.historicallearning.model.MediaResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class FavoriteService {
    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private LiteratureService literatureService;

    @Autowired
    private MediaResourceService mediaResourceService;

    public boolean addFavorite(Long userId, Long targetId, String targetType) {
        Optional<Favorite> existing = favoriteRepository.findByUserIdAndTargetIdAndTargetType(userId, targetId, targetType);
        if (existing.isPresent()) {
            return false;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setTargetId(targetId);
        favorite.setTargetType(targetType);
        favoriteRepository.save(favorite);

        if ("literature".equals(targetType)) {
            literatureService.incrementFavoriteCount(targetId);
        } else if ("media".equals(targetType)) {
            mediaResourceService.incrementFavoriteCount(targetId);
        }

        return true;
    }

    public boolean removeFavorite(Long userId, Long targetId, String targetType) {
        Optional<Favorite> existing = favoriteRepository.findByUserIdAndTargetIdAndTargetType(userId, targetId, targetType);
        if (!existing.isPresent()) {
            return false;
        }
        favoriteRepository.delete(existing.get());

        if ("literature".equals(targetType)) {
            literatureService.decrementFavoriteCount(targetId);
        } else if ("media".equals(targetType)) {
            mediaResourceService.decrementFavoriteCount(targetId);
        }

        return true;
    }

    public boolean isFavorited(Long userId, Long targetId, String targetType) {
        return favoriteRepository.existsByUserIdAndTargetIdAndTargetType(userId, targetId, targetType);
    }

    public long getFavoriteCount(Long targetId, String targetType) {
        return favoriteRepository.countByTargetIdAndTargetType(targetId, targetType);
    }

    public List<Favorite> getUserFavorites(Long userId) {
        return favoriteRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }

    public List<Favorite> getUserFavoritesByType(Long userId, String targetType) {
        return favoriteRepository.findByUserIdAndTargetTypeOrderByCreateTimeDesc(userId, targetType);
    }

    public Map<String, Object> toggleFavorite(Long userId, Long targetId, String targetType) {
        Map<String, Object> result = new HashMap<>();
        Optional<Favorite> existing = favoriteRepository.findByUserIdAndTargetIdAndTargetType(userId, targetId, targetType);
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            if ("literature".equals(targetType)) {
                literatureService.decrementFavoriteCount(targetId);
            } else if ("media".equals(targetType)) {
                mediaResourceService.decrementFavoriteCount(targetId);
            }
            result.put("isFavorited", false);
            result.put("favoriteCount", getFavoriteCount(targetId, targetType));
        } else {
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setTargetId(targetId);
            favorite.setTargetType(targetType);
            favoriteRepository.save(favorite);
            if ("literature".equals(targetType)) {
                literatureService.incrementFavoriteCount(targetId);
            } else if ("media".equals(targetType)) {
                mediaResourceService.incrementFavoriteCount(targetId);
            }
            result.put("isFavorited", true);
            result.put("favoriteCount", getFavoriteCount(targetId, targetType));
        }
        return result;
    }

    public Map<String, Object> getUserFavoritesWithDetails(Long userId) {
        List<Favorite> favorites = favoriteRepository.findByUserIdOrderByCreateTimeDesc(userId);
        List<Map<String, Object>> litList = new ArrayList<>();
        List<Map<String, Object>> mediaList = new ArrayList<>();
        for (Favorite fav : favorites) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", fav.getId());
            item.put("targetId", fav.getTargetId());
            item.put("targetType", fav.getTargetType());
            item.put("createTime", fav.getCreateTime());
            if ("literature".equals(fav.getTargetType())) {
                Optional<Literature> litOpt = literatureService.getLiteratureById(fav.getTargetId());
                if (litOpt.isPresent()) {
                    Literature lit = litOpt.get();
                    item.put("title", lit.getTitle());
                    item.put("description", lit.getDescription());
                }
                litList.add(item);
            } else if ("media".equals(fav.getTargetType())) {
                Optional<MediaResource> mediaOpt = mediaResourceService.getMediaResourceById(fav.getTargetId());
                if (mediaOpt.isPresent()) {
                    MediaResource media = mediaOpt.get();
                    item.put("title", media.getTitle());
                    item.put("description", media.getDescription());
                    item.put("coverImage", media.getCoverUrl());
                }
                mediaList.add(item);
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("literature", litList);
        result.put("media", mediaList);
        result.put("total", favorites.size());
        return result;
    }
}
