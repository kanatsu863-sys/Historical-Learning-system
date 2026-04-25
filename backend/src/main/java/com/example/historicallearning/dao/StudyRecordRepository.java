package com.example.historicallearning.dao;

import com.example.historicallearning.model.StudyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StudyRecordRepository extends JpaRepository<StudyRecord, Long> {
    List<StudyRecord> findByUserIdOrderByCreateTimeDesc(Long userId);
    List<StudyRecord> findByUserIdAndType(Long userId, String type);
    List<StudyRecord> findByUserIdAndCreateTimeBetween(Long userId, LocalDateTime start, LocalDateTime end);
    boolean existsByUserIdAndTypeAndCreateTimeBetween(Long userId, String type, LocalDateTime start, LocalDateTime end);
}
