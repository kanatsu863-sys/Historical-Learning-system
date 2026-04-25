package com.example.historicallearning.dao;

import com.example.historicallearning.model.Literature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LiteratureRepository extends JpaRepository<Literature, Long> {
    List<Literature> findByCategory(String category);
    List<Literature> findByPeriod(String period);
    List<Literature> findByTitleContaining(String title);
}
