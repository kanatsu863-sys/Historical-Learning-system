package com.example.historicallearning.controller;

import com.example.historicallearning.dao.StudyRecordRepository;
import com.example.historicallearning.dao.WrongQuestionRepository;
import com.example.historicallearning.model.Question;
import com.example.historicallearning.model.QuestionBank;
import com.example.historicallearning.model.StudyRecord;
import com.example.historicallearning.model.User;
import com.example.historicallearning.model.WrongQuestion;
import com.example.historicallearning.service.AiAssistantService;
import com.example.historicallearning.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiAssistantService aiAssistantService;

    @Autowired
    private UserService userService;

    @Autowired
    private StudyRecordRepository studyRecordRepository;

    @Autowired
    private WrongQuestionRepository wrongQuestionRepository;

    private static final Map<Integer, String> QUESTION_TYPE_MAP = Map.of(
            1, "单选题",
            2, "多选题",
            3, "判断题"
    );

    @GetMapping("/analyze/{userId}")
    public ResponseEntity<Map<String, Object>> analyzeLearning(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Optional<User> userOpt = userService.getUserById(userId);
            if (userOpt.isEmpty()) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return ResponseEntity.badRequest().body(result);
            }
            User user = userOpt.get();

            int studyDays = user.getStudyDays() != null ? user.getStudyDays() : 0;
            int completedQuestions = user.getCompletedQuestions() != null ? user.getCompletedQuestions() : 0;
            int correctQuestions = user.getCorrectQuestions() != null ? user.getCorrectQuestions() : 0;
            int correctRate = completedQuestions > 0 ? Math.round((float) correctQuestions / completedQuestions * 100) : 0;

            List<WrongQuestion> wrongQuestions = wrongQuestionRepository.findByUserId(userId);
            int wrongCount = wrongQuestions.size();

            List<StudyRecord> dailyRecords = studyRecordRepository.findByUserIdAndType(userId, "daily");
            List<StudyRecord> sectionRecords = studyRecordRepository.findByUserIdAndType(userId, "section");
            int dailyCount = dailyRecords.size();
            int sectionCount = sectionRecords.size();

            StringBuilder prompt = new StringBuilder();
            prompt.append("我是一名历史学习系统的学生，以下是我的详细学习数据：\n\n");

            prompt.append("【基础学习数据】\n");
            prompt.append("- 累计学习天数：").append(studyDays).append(" 天\n");
            prompt.append("- 完成题目总数：").append(completedQuestions).append(" 道\n");
            prompt.append("- 答对题目数：").append(correctQuestions).append(" 道\n");
            prompt.append("- 正确率：").append(correctRate).append("%\n");
            prompt.append("- 错题数量：").append(wrongCount).append(" 道\n");
            prompt.append("- 每日练习次数：").append(dailyCount).append(" 次\n");
            prompt.append("- 章节练习次数：").append(sectionCount).append(" 次\n\n");

            Map<String, Long> typeDistribution = new LinkedHashMap<>();
            Map<String, Long> bankDistribution = new LinkedHashMap<>();
            List<Map<String, Object>> wrongDetailList = new ArrayList<>();

            for (WrongQuestion wq : wrongQuestions) {
                Question q = wq.getQuestion();
                if (q == null) continue;

                String typeName = QUESTION_TYPE_MAP.getOrDefault(q.getQuestionType(), "其他题型");
                typeDistribution.merge(typeName, 1L, Long::sum);

                String bankName = "未知题库";
                if (q.getQuestionBank() != null && q.getQuestionBank().getName() != null) {
                    bankName = q.getQuestionBank().getName();
                }
                bankDistribution.merge(bankName, 1L, Long::sum);

                Map<String, Object> detail = new LinkedHashMap<>();
                detail.put("content", truncateContent(q.getContent(), 80));
                detail.put("type", typeName);
                detail.put("bankName", bankName);
                detail.put("correctAnswer", q.getAnswer() != null ? truncateContent(q.getAnswer(), 30) : "无");
                detail.put("userAnswer", wq.getUserAnswer() != null ? truncateContent(wq.getUserAnswer(), 30) : "未作答");
                detail.put("explanation", q.getExplanation() != null ? truncateContent(q.getExplanation(), 60) : "无解析");
                wrongDetailList.add(detail);
            }

            if (!wrongQuestions.isEmpty()) {
                prompt.append("【错题题型分布】\n");
                typeDistribution.forEach((type, count) ->
                        prompt.append("- ").append(type).append("：").append(count).append(" 道（占比 ")
                                .append(String.format("%.1f", count * 100.0 / wrongCount)).append("%）\n"));
                prompt.append("\n");

                prompt.append("【错题来源分布】\n");
                bankDistribution.forEach((bank, count) ->
                        prompt.append("- ").append(bank).append("：").append(count).append(" 道（占比 ")
                                .append(String.format("%.1f", count * 100.0 / wrongCount)).append("%）\n"));
                prompt.append("\n");

                int showCount = Math.min(wrongDetailList.size(), 5);
                prompt.append("【典型错题示例】（最多展示5道）\n");
                for (int i = 0; i < showCount; i++) {
                    Map<String, Object> d = wrongDetailList.get(i);
                    prompt.append("  错题").append(i + 1).append("：\n");
                    prompt.append("    题目：").append(d.get("content")).append("\n");
                    prompt.append("    题型：").append(d.get("type")).append(" | 来源：").append(d.get("bankName")).append("\n");
                    prompt.append("    我的答案：").append(d.get("userAnswer")).append(" | 正确答案：").append(d.get("correctAnswer")).append("\n");
                    prompt.append("    解析：").append(d.get("explanation")).append("\n");
                }
                prompt.append("\n");

                prompt.append("【错因初步分析】\n");
                long singleWrong = typeDistribution.getOrDefault("单选题", 0L);
                long multiWrong = typeDistribution.getOrDefault("多选题", 0L);
                long judgeWrong = typeDistribution.getOrDefault("判断题", 0L);

                if (multiWrong > singleWrong && multiWrong > judgeWrong) {
                    prompt.append("- 多选题错误最多，可能存在对知识点理解不够全面、遗漏选项的问题\n");
                }
                if (singleWrong > multiWrong && singleWrong > judgeWrong) {
                    prompt.append("- 单选题错误最多，可能存在概念混淆、对细节把握不准的问题\n");
                }
                if (judgeWrong > singleWrong && judgeWrong > multiWrong) {
                    prompt.append("- 判断题错误最多，可能存在对史实判断不清、审题不够仔细的问题\n");
                }

                boolean hasShortUserAnswer = wrongDetailList.stream()
                        .anyMatch(d -> {
                            String ua = String.valueOf(d.get("userAnswer"));
                            return "未作答".equals(ua) || ua.length() <= 2;
                        });
                if (hasShortUserAnswer) {
                    prompt.append("- 部分错题存在未作答或极短答案的情况，可能存在知识盲区或审题不清\n");
                }

                boolean hasSimilarAnswer = wrongDetailList.stream()
                        .anyMatch(d -> {
                            String ua = String.valueOf(d.get("userAnswer"));
                            String ca = String.valueOf(d.get("correctAnswer"));
                            return ua.length() > 1 && ca.length() > 1 && ua.length() > ca.length() * 0.5;
                        });
                if (hasSimilarAnswer) {
                    prompt.append("- 部分错题的答案与正确答案有部分重合，可能存在计算失误或选项混淆\n");
                }
                prompt.append("\n");
            }

            prompt.append("【学习水平自评】\n");
            if (correctRate >= 80) {
                prompt.append("我的正确率还不错，但我想保持这个水平并继续突破瓶颈。\n");
            } else if (correctRate >= 60) {
                prompt.append("我的正确率中等偏上，但仍有不少知识漏洞需要填补。\n");
            } else if (correctRate >= 40) {
                prompt.append("我的正确率一般，很多知识点掌握不牢固，需要加强薄弱环节。\n");
            } else if (completedQuestions > 0) {
                prompt.append("我的正确率比较低，急需改善学习方法和夯实基础知识。\n");
            } else {
                prompt.append("我刚开始使用这个系统，还没有太多做题记录，希望得到入门指导。\n");
            }

            prompt.append("\n请根据以上详细数据，从以下维度给我专业且有针对性的历史学习建议：\n");
            prompt.append("1. 知识薄弱点定位：根据错题分布指出我最需要加强的知识领域\n");
            prompt.append("2. 错因深度分析：分析我可能的错误原因（概念理解偏差、审题不清、知识迁移不足等）\n");
            prompt.append("3. 个性化学习策略：给出具体可执行的学习方法和复习计划\n");
            prompt.append("4. 鼓励与展望：用积极的方式激励我继续努力");

            String aiResponse = aiAssistantService.analyzeLearningData(prompt.toString());

            List<Map<String, Object>> wrongDetailsForFrontend = wrongDetailList.stream().limit(5).collect(Collectors.toList());

            result.put("success", true);
            result.put("analysis", aiResponse);
            result.put("studyData", Map.of(
                    "studyDays", studyDays,
                    "completedQuestions", completedQuestions,
                    "correctQuestions", correctQuestions,
                    "correctRate", correctRate,
                    "wrongCount", wrongCount,
                    "dailyCount", dailyCount,
                    "sectionCount", sectionCount
            ));
            result.put("wrongTypeDistribution", typeDistribution);
            result.put("wrongBankDistribution", bankDistribution);
            result.put("wrongDetails", wrongDetailsForFrontend);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "AI 分析失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    private String truncateContent(String content, int maxLen) {
        if (content == null) return "无";
        content = content.replaceAll("\\s+", " ").trim();
        if (content.length() <= maxLen) return content;
        return content.substring(0, maxLen) + "...";
    }
}
