package com.example.historicallearning.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@Entity
@Table(name = "question")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "question_type", nullable = false)
    private Integer questionType; // 1: 单选题, 2: 多选题, 3: 判断题

    @Column(columnDefinition = "text")
    private String options; // JSON格式存储选项
    @Column(columnDefinition = "text")
    private String answer; // 正确答案
    @Column(columnDefinition = "text")
    private String explanation; // 解析
    private Integer score; // 分值

    @ManyToOne
    @JoinColumn(name = "question_bank_id")
    private QuestionBank questionBank;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WrongQuestion> wrongQuestions;
}
