package com.example.historicallearning.service;

import com.example.historicallearning.dao.StudyRecordRepository;
import com.example.historicallearning.dao.UserRepository;
import com.example.historicallearning.dao.PostRepository;
import com.example.historicallearning.model.StudyRecord;
import com.example.historicallearning.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudyRecordService {

    @Autowired
    private StudyRecordRepository studyRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @Transactional
    public StudyRecord saveStudyRecord(StudyRecord record) {
        updateUserStats(record);
        StudyRecord saved = studyRecordRepository.save(record);
        return saved;
    }

    private void updateUserStats(StudyRecord record) {
        User user = userRepository.findById(record.getUserId()).orElse(null);
        if (user == null) return;

        if ("daily".equals(record.getType())) {
            LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
            LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
            boolean alreadyStudiedToday = studyRecordRepository
                    .existsByUserIdAndTypeAndCreateTimeBetween(user.getId(), "daily", startOfDay, endOfDay);
            if (!alreadyStudiedToday) {
                user.setStudyDays(user.getStudyDays() + 1);
            }
        }

        user.setCompletedQuestions(user.getCompletedQuestions() + record.getCompletedQuestions());
        user.setCorrectQuestions(user.getCorrectQuestions() + record.getCorrectCount());

        if ("section".equals(record.getType()) && record.getDuration() != null) {
            user.setTotalStudyTime(user.getTotalStudyTime() + record.getDuration());
        }

        userRepository.save(user);
    }

    public List<StudyRecord> getStudyRecordsByUserId(Long userId) {
        return studyRecordRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }

    public Map<String, Object> getWeeklyStats(Long userId) {
        LocalDate today = LocalDate.now();
        DayOfWeek firstDayOfWeek = DayOfWeek.MONDAY;
        LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek));
        LocalDateTime startOfWeekDateTime = startOfWeek.atStartOfDay();
        LocalDateTime endOfWeekDateTime = today.atTime(LocalTime.MAX);

        List<StudyRecord> weeklyRecords = studyRecordRepository
                .findByUserIdAndCreateTimeBetween(userId, startOfWeekDateTime, endOfWeekDateTime);

        int completedDays = (int) weeklyRecords.stream()
                .filter(r -> "daily".equals(r.getType()))
                .map(r -> r.getCreateTime().toLocalDate())
                .distinct()
                .count();

        int completedQuestions = weeklyRecords.stream()
                .mapToInt(StudyRecord::getCompletedQuestions)
                .sum();

        int correctCount = weeklyRecords.stream()
                .mapToInt(StudyRecord::getCorrectCount)
                .sum();

        double correctRate = completedQuestions > 0
                ? Math.round((double) correctCount / completedQuestions * 10000) / 100.0
                : 0;

        int studyTime = weeklyRecords.stream()
                .filter(r -> r.getDuration() != null)
                .mapToInt(StudyRecord::getDuration)
                .sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("completedDays", completedDays);
        stats.put("completedQuestions", completedQuestions);
        stats.put("correctRate", correctRate);
        stats.put("studyTime", studyTime);
        return stats;
    }

    public List<StudyRecord> getRecentStudyRecords(Long userId, int limit) {
        List<StudyRecord> allRecords = studyRecordRepository.findByUserIdOrderByCreateTimeDesc(userId);
        if (limit > 0 && allRecords.size() > limit) {
            return allRecords.subList(0, limit);
        }
        return allRecords;
    }

    public Map<String, Object> getStudyStatsByUserId(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        Map<String, Object> stats = new HashMap<>();
        if (user == null) {
            stats.put("studyDays", 0);
            stats.put("completedQuestions", 0);
            stats.put("correctRate", 0);
            stats.put("postCount", 0);
            return stats;
        }

        double correctRate = user.getCompletedQuestions() > 0
                ? Math.round((double) user.getCorrectQuestions() / user.getCompletedQuestions() * 10000) / 100.0
                : 0;

        stats.put("studyDays", user.getStudyDays());
        stats.put("completedQuestions", user.getCompletedQuestions());
        stats.put("correctRate", correctRate);
        stats.put("postCount", postRepository.findByUser_Id(userId).size());
        return stats;
    }
}
