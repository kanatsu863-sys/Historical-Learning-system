package com.example.historicallearning.service;

import com.example.historicallearning.dao.QuestionRepository;
import com.example.historicallearning.model.Question;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    public Question createQuestion(Question question) {
        return questionRepository.save(question);
    }

    public Question updateQuestion(Question question) {
        return questionRepository.save(question);
    }

    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }

    public Optional<Question> getQuestionById(Long id) {
        return questionRepository.findById(id);
    }

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public List<Question> getQuestionsByBankId(Long bankId) {
        return questionRepository.findByQuestionBankId(bankId);
    }

    public Question getRandomQuestion() {
        return questionRepository.findRandomQuestion();
    }

    public List<Question> getRandomQuestionsByBankId(Long bankId, Integer limit) {
        return questionRepository.findRandomQuestionsByBankId(bankId, limit);
    }
   // 从所有题库中随机获取题目
    public List<Question> getRandomQuestions(Integer limit) {
        return questionRepository.findRandomQuestions(limit);
    }

    // 从多个题库中随机获取题目
    public List<Question> getRandomQuestionsByBankIds(List<Long> bankIds, Integer limit) {
        return questionRepository.findRandomQuestionsByBankIds(bankIds, limit);
    }
}
