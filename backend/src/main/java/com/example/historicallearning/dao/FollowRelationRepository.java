package com.example.historicallearning.dao;

import com.example.historicallearning.model.FollowRelation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRelationRepository extends JpaRepository<FollowRelation, Long> {
    Optional<FollowRelation> findByFollowerIdAndFollowingId(Long followerId, Long followingId);
    void deleteByFollowerIdAndFollowingId(Long followerId, Long followingId);
    boolean existsByFollowerIdAndFollowingId(Long followerId, Long followingId);
    long countByFollowerId(Long followerId);
    long countByFollowingId(Long followingId);
    Page<FollowRelation> findByFollowerIdOrderByCreatedAtDesc(Long followerId, Pageable pageable);
    Page<FollowRelation> findByFollowingIdOrderByCreatedAtDesc(Long followingId, Pageable pageable);
    List<FollowRelation> findByFollowerId(Long followerId);
    List<FollowRelation> findByFollowingId(Long followingId);
}
