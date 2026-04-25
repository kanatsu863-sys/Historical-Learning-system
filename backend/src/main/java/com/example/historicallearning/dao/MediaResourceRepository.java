package com.example.historicallearning.dao;

import com.example.historicallearning.model.MediaResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MediaResourceRepository extends JpaRepository<MediaResource, Long> {
    List<MediaResource> findByMediaType(String mediaType);
    List<MediaResource> findByCategory(String category);
    List<MediaResource> findByPeriod(String period);

    @Query("SELECT m FROM MediaResource m WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.category) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<MediaResource> searchByKeyword(@Param("keyword") String keyword);
}
