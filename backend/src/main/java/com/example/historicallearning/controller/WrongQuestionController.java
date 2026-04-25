package com.example.historicallearning.controller;

import com.example.historicallearning.model.WrongQuestion;
import com.example.historicallearning.service.WrongQuestionService;
import com.example.historicallearning.service.UserService;
import com.example.historicallearning.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/wrong-questions")
public class WrongQuestionController {

    @Autowired
    private WrongQuestionService wrongQuestionService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private QuestionService questionService;

    @PostMapping
    public ResponseEntity<WrongQuestion> addWrongQuestion(@RequestBody WrongQuestionRequest request) {
        var user = userService.getUserById(request.getUserId());
        var question = questionService.getQuestionById(request.getQuestionId());
        
        if (user.isPresent() && question.isPresent()) {
            WrongQuestion wrongQuestion = wrongQuestionService.addWrongQuestion(user.get(), question.get(), request.getUserAnswer());
            return new ResponseEntity<>(wrongQuestion, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
    
    // 内部类用于接收请求参数
    static class WrongQuestionRequest {
        private Long userId;
        private Long questionId;
        private String userAnswer;
        
        public Long getUserId() {
            return userId;
        }
        
        public void setUserId(Long userId) {
            this.userId = userId;
        }
        
        public Long getQuestionId() {
            return questionId;
        }
        
        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }
        
        public String getUserAnswer() {
            return userAnswer;
        }
        
        public void setUserAnswer(String userAnswer) {
            this.userAnswer = userAnswer;
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<WrongQuestion>> getWrongQuestionsByUserId(@PathVariable Long userId) {
        List<WrongQuestion> wrongQuestions = wrongQuestionService.getWrongQuestionsByUserId(userId);
        return new ResponseEntity<>(wrongQuestions, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeWrongQuestion(@PathVariable Long id) {
        wrongQuestionService.removeWrongQuestion(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> clearWrongQuestionsByUserId(@PathVariable Long userId) {
        wrongQuestionService.clearWrongQuestionsByUserId(userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
