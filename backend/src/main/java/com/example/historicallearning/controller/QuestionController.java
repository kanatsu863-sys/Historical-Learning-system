package com.example.historicallearning.controller;

import com.example.historicallearning.model.Question;
import com.example.historicallearning.model.QuestionBank;
import com.example.historicallearning.service.QuestionService;
import com.example.historicallearning.service.QuestionBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @Autowired
    private QuestionBankService questionBankService;

    @PostMapping
    public ResponseEntity<Question> createQuestion(@RequestBody Map<String, Object> payload) {
        try {
            Question question = new Question();
            question.setContent((String) payload.get("content"));
            question.setQuestionType(((Number) payload.get("questionType")).intValue());
            question.setOptions((String) payload.get("options"));
            question.setAnswer((String) payload.get("answer"));
            question.setExplanation((String) payload.get("explanation"));
            if (payload.get("score") != null) {
                question.setScore(((Number) payload.get("score")).intValue());
            }
            if (payload.get("questionBankId") != null) {
                Long bankId = ((Number) payload.get("questionBankId")).longValue();
                Optional<QuestionBank> bank = questionBankService.getQuestionBankById(bankId);
                bank.ifPresent(question::setQuestionBank);
            }
            Question createdQuestion = questionService.createQuestion(question);
            return new ResponseEntity<>(createdQuestion, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<List<Question>> getAllQuestions() {
        List<Question> questions = questionService.getAllQuestions();
        return new ResponseEntity<>(questions, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Question> getQuestionById(@PathVariable Long id) {
        Optional<Question> question = questionService.getQuestionById(id);
        return question.map(ResponseEntity::ok).orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Question> updateQuestion(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Optional<Question> existingQuestion = questionService.getQuestionById(id);
        if (existingQuestion.isPresent()) {
            try {
                Question question = existingQuestion.get();
                if (payload.get("content") != null) {
                    question.setContent((String) payload.get("content"));
                }
                if (payload.get("questionType") != null) {
                    question.setQuestionType(((Number) payload.get("questionType")).intValue());
                }
                if (payload.get("options") != null) {
                    question.setOptions((String) payload.get("options"));
                }
                if (payload.get("answer") != null) {
                    question.setAnswer((String) payload.get("answer"));
                }
                if (payload.get("explanation") != null) {
                    question.setExplanation((String) payload.get("explanation"));
                }
                if (payload.get("score") != null) {
                    question.setScore(((Number) payload.get("score")).intValue());
                }
                if (payload.get("questionBankId") != null) {
                    Long bankId = ((Number) payload.get("questionBankId")).longValue();
                    Optional<QuestionBank> bank = questionBankService.getQuestionBankById(bankId);
                    bank.ifPresent(question::setQuestionBank);
                }
                Question updatedQuestion = questionService.updateQuestion(question);
                return new ResponseEntity<>(updatedQuestion, HttpStatus.OK);
            } catch (Exception e) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        Optional<Question> question = questionService.getQuestionById(id);
        if (question.isPresent()) {
            questionService.deleteQuestion(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/bank/{bankId}")
    public ResponseEntity<List<Question>> getQuestionsByBankId(@PathVariable Long bankId) {
        List<Question> questions = questionService.getQuestionsByBankId(bankId);
        return new ResponseEntity<>(questions, HttpStatus.OK);
    }

    @GetMapping("/random")
    public ResponseEntity<Question> getRandomQuestion() {
        Question question = questionService.getRandomQuestion();
        return new ResponseEntity<>(question, HttpStatus.OK);
    }

    @GetMapping("/random/{bankId}/{limit}")
    public ResponseEntity<List<Question>> getRandomQuestionsByBankId(@PathVariable Long bankId, @PathVariable Integer limit) {
        List<Question> questions = questionService.getRandomQuestionsByBankId(bankId, limit);
        return new ResponseEntity<>(questions, HttpStatus.OK);
    }
    
    @GetMapping("/random/all/{limit}")
    public ResponseEntity<List<Question>> getRandomQuestions(@PathVariable Integer limit) {
        List<Question> questions = questionService.getRandomQuestions(limit);
        return new ResponseEntity<>(questions, HttpStatus.OK);
    }

    @GetMapping("/random/banks/{bankIds}/{limit}")
    public ResponseEntity<List<Question>> getRandomQuestionsByBankIds(@PathVariable String bankIds, @PathVariable Integer limit) {
        try {
            // 将逗号分隔的bankIds字符串转换为List<Long>
            List<Long> bankIdList = java.util.Arrays.stream(bankIds.split(","))
                    .map(Long::parseLong)
                    .collect(java.util.stream.Collectors.toList());
            
            List<Question> questions = questionService.getRandomQuestionsByBankIds(bankIdList, limit);
            return new ResponseEntity<>(questions, HttpStatus.OK);
        } catch (NumberFormatException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
}
