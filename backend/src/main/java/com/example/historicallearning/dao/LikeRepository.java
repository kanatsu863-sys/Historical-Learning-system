package com.example.historicallearning.dao;

import com.example.historicallearning.model.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByUserIdAndTargetIdAndTargetType(Long userId, Long targetId, String targetType);
    List<Like> findByTargetIdAndTargetType(Long targetId, String targetType);
    List<Like> findByUserId(Long userId);
    Long countByTargetIdAndTargetType(Long targetId, String targetType);
    boolean existsByUserIdAndTargetIdAndTargetType(Long userId, Long targetId, String targetType);
}
