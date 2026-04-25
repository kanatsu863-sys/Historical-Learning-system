package com.example.historicallearning.dao;

import com.example.historicallearning.model.WrongQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WrongQuestionRepository extends JpaRepository<WrongQuestion, Long> {
    List<WrongQuestion> findByUserId(Long userId);
    List<WrongQuestion> findByUserIdAndQuestionId(Long userId, Long questionId);
}
