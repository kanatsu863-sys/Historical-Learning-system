package com.example.historicallearning.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "literature")
public class Literature {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String author;
    private String content;
    private String category;
    private String period; // 历史时期，如唐朝
    private String fileUrl; // 文件路径
    private Long views;
    private String description;
    @Column(columnDefinition = "INTEGER DEFAULT 0")
    private Long likeCount;
    @Column(columnDefinition = "INTEGER DEFAULT 0")
    private Long favoriteCount;

    @ManyToOne
    @JoinColumn(name = "uploader_id")
    private User uploader;
}
