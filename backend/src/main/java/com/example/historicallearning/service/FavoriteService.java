package com.example.historicallearning.service;

import com.example.historicallearning.dao.FavoriteRepository;
import com.example.historicallearning.model.Favorite;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}
