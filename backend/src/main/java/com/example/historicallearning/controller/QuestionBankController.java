package com.example.historicallearning.controller;

import com.example.historicallearning.model.QuestionBank;
import com.example.historicallearning.service.QuestionBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/question-banks")
public class QuestionBankController {

    @Autowired
    private QuestionBankService questionBankService;

    @PostMapping
    public ResponseEntity<QuestionBank> createQuestionBank(@RequestBody QuestionBank questionBank) {
        QuestionBank createdBank = questionBankService.createQuestionBank(questionBank);
        return new ResponseEntity<>(createdBank, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<QuestionBank>> getAllQuestionBanks() {
        List<QuestionBank> banks = questionBankService.getAllQuestionBanks();
        return new ResponseEntity<>(banks, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuestionBank> getQuestionBankById(@PathVariable Long id) {
        Optional<QuestionBank> bank = questionBankService.getQuestionBankById(id);
        return bank.map(ResponseEntity::ok).orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuestionBank> updateQuestionBank(@PathVariable Long id, @RequestBody QuestionBank questionBank) {
        Optional<QuestionBank> existingBank = questionBankService.getQuestionBankById(id);
        if (existingBank.isPresent()) {
            // 暂时注释，修复编译错误
            // questionBank.setId(id);
            QuestionBank updatedBank = questionBankService.updateQuestionBank(questionBank);
            return new ResponseEntity<>(updatedBank, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestionBank(@PathVariable Long id) {
        Optional<QuestionBank> bank = questionBankService.getQuestionBankById(id);
        if (bank.isPresent()) {
            questionBankService.deleteQuestionBank(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
