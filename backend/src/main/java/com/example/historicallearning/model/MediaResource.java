package com.example.historicallearning.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@Entity
@Table(name = "media_resource")
public class MediaResource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;
    private String mediaType; // 类型：audio, video
    private String fileUrl; // 文件路径
    private String coverUrl; // 封面图片路径
    private Long duration; // 时长（秒）
    private String category;
    private String period; // 历史时期，如唐朝
    private Long views;
    @Temporal(TemporalType.DATE)
    @Column(name = "publish_date")
    private Date publishDate;
    @Column(columnDefinition = "INTEGER DEFAULT 0")
    private Long likeCount;
    @Column(columnDefinition = "INTEGER DEFAULT 0")
    private Long favoriteCount;

    @ManyToOne
    @JoinColumn(name = "uploader_id")
    private User uploader;
}
