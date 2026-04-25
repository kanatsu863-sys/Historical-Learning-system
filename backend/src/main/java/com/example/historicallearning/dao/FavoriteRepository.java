package com.example.historicallearning.dao;

import com.example.historicallearning.model.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    Optional<Favorite> findByUserIdAndTargetIdAndTargetType(Long userId, Long targetId, String targetType);
    List<Favorite> findByUserIdAndTargetTypeOrderByCreateTimeDesc(Long userId, String targetType);
    List<Favorite> findByUserIdOrderByCreateTimeDesc(Long userId);
    Long countByTargetIdAndTargetType(Long targetId, String targetType);
    boolean existsByUserIdAndTargetIdAndTargetType(Long userId, Long targetId, String targetType);
    void deleteByUserIdAndTargetIdAndTargetType(Long userId, Long targetId, String targetType);
}
