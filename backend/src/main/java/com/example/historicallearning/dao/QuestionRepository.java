package com.example.historicallearning.dao;

import com.example.historicallearning.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByQuestionBankId(Long questionBankId);
    List<Question> findByQuestionType(Integer questionType);
    
    @Query(value = "SELECT * FROM question ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Question findRandomQuestion();
    
    @Query(value = "SELECT * FROM question WHERE question_bank_id = ?1 ORDER BY RAND() LIMIT ?2", nativeQuery = true)
    List<Question> findRandomQuestionsByBankId(Long bankId, Integer limit);
    
    @Query(value = "SELECT * FROM question ORDER BY RAND() LIMIT ?1", nativeQuery = true)
    List<Question> findRandomQuestions(Integer limit);

    @Query(value = "SELECT * FROM question WHERE question_bank_id IN (:bankIds) ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<Question> findRandomQuestionsByBankIds(@Param("bankIds") List<Long> bankIds, @Param("limit") Integer limit);
}
