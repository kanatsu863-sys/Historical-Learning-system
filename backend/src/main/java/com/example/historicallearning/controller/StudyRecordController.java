package com.example.historicallearning.controller;

import com.example.historicallearning.model.StudyRecord;
import com.example.historicallearning.service.StudyRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study-records")
public class StudyRecordController {

    @Autowired
    private StudyRecordService studyRecordService;

    @PostMapping
    public ResponseEntity<StudyRecord> saveStudyRecord(@RequestBody StudyRecord record) {
        StudyRecord saved = studyRecordService.saveStudyRecord(record);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<StudyRecord>> getStudyRecordsByUserId(@PathVariable Long userId) {
        List<StudyRecord> records = studyRecordService.getStudyRecordsByUserId(userId);
        return new ResponseEntity<>(records, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}/weekly-stats")
    public ResponseEntity<Map<String, Object>> getWeeklyStats(@PathVariable Long userId) {
        Map<String, Object> stats = studyRecordService.getWeeklyStats(userId);
        return new ResponseEntity<>(stats, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<List<StudyRecord>> getRecentStudyRecords(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        List<StudyRecord> records = studyRecordService.getRecentStudyRecords(userId, limit);
        return new ResponseEntity<>(records, HttpStatus.OK);
    }
}
