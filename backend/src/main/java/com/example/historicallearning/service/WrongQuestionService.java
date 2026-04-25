package com.example.historicallearning.service;

import com.example.historicallearning.dao.WrongQuestionRepository;
import com.example.historicallearning.model.Question;
import com.example.historicallearning.model.User;
import com.example.historicallearning.model.WrongQuestion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WrongQuestionService {

    @Autowired
    private WrongQuestionRepository wrongQuestionRepository;

    public WrongQuestion addWrongQuestion(User user, Question question, String userAnswer) {
        // 检查是否已经存在该错题
        List<WrongQuestion> existing = wrongQuestionRepository.findByUserIdAndQuestionId(user.getId(), question.getId());
        if (!existing.isEmpty()) {
            return existing.get(0);
        }
        
        WrongQuestion wrongQuestion = new WrongQuestion();
        wrongQuestion.setUser(user);
        wrongQuestion.setQuestion(question);
        wrongQuestion.setUserAnswer(userAnswer);
        wrongQuestion.setAddedTime(LocalDateTime.now());
        return wrongQuestionRepository.save(wrongQuestion);
    }

    public List<WrongQuestion> getWrongQuestionsByUserId(Long userId) {
        return wrongQuestionRepository.findByUserId(userId);
    }

    public void removeWrongQuestion(Long id) {
        wrongQuestionRepository.deleteById(id);
    }
    
    public void clearWrongQuestionsByUserId(Long userId) {
        List<WrongQuestion> wrongQuestions = wrongQuestionRepository.findByUserId(userId);
        wrongQuestionRepository.deleteAll(wrongQuestions);
    }
}
