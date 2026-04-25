package com.example.historicallearning.service;

import com.example.historicallearning.dao.QuestionBankRepository;
import com.example.historicallearning.model.QuestionBank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuestionBankService {

    @Autowired
    private QuestionBankRepository questionBankRepository;

    public QuestionBank createQuestionBank(QuestionBank questionBank) {
        return questionBankRepository.save(questionBank);
    }

    public QuestionBank updateQuestionBank(QuestionBank questionBank) {
        return questionBankRepository.save(questionBank);
    }

    public void deleteQuestionBank(Long id) {
        questionBankRepository.deleteById(id);
    }

    public Optional<QuestionBank> getQuestionBankById(Long id) {
        return questionBankRepository.findById(id);
    }

    public List<QuestionBank> getAllQuestionBanks() {
        return questionBankRepository.findAll();
    }
}
