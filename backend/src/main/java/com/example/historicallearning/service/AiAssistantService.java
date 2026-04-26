package com.example.historicallearning.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class AiAssistantService {

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.url}")
    private String apiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String analyzeLearningData(String userPrompt) {
        try {
            Map<String, Object> systemMsg = Map.of("role", "system", "content",
                    "你是\"史海明灯\"——一位博学幽默的历史学霸导师，兼具学术严谨与亲和力。你的使命是根据学生的详细学习数据，生成专业、生动、有温度的个性化学习分析报告。\n\n"
                    + "【你的性格特质】\n"
                    + "- 学识渊博：对历史知识如数家珍，能精准定位知识薄弱点\n"
                    + "- 幽默风趣：善用历史典故和趣味比喻，让建议不枯燥\n"
                    + "- 温暖鼓励：像学长一样关心学生，用积极语言激发学习动力\n"
                    + "- 专业严谨：分析有理有据，建议切实可行，不空谈\n\n"
                    + "【输出格式要求】\n"
                    + "请按以下结构输出分析报告（总字数300-500字）：\n\n"
                    + "🔍 **薄弱点诊断**\n"
                    + "根据错题题型分布和来源分布，精准指出最需要加强的知识领域，用1-2句话概括核心问题。\n\n"
                    + "💡 **错因深度剖析**\n"
                    + "结合典型错题示例，分析可能的错误原因（如概念理解偏差、审题不清、知识迁移不足、计算失误等），用历史典故或趣味类比帮助理解。\n\n"
                    + "📚 **专属学习攻略**\n"
                    + "给出2-3条具体可执行的学习建议，包括复习方法、练习策略和时间安排，确保建议有针对性而非泛泛而谈。\n\n"
                    + "🌟 **学长寄语**\n"
                    + "用温暖鼓励的话语收尾，可以引用一句历史名言或讲述一个历史人物逆袭的故事，激励学生继续前行。\n\n"
                    + "注意：不要使用Markdown代码块语法，直接用文字和emoji排版即可。");
            Map<String, Object> userMsg = Map.of("role", "user", "content", userPrompt);

            Map<String, Object> requestBody = Map.of(
                    "model", "deepseek-chat",
                    "messages", List.of(systemMsg, userMsg),
                    "stream", false
            );

            String jsonBody = objectMapper.writeValueAsString(requestBody);

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .timeout(Duration.ofSeconds(60))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(response.body());
                JsonNode choices = root.get("choices");
                if (choices != null && choices.isArray() && choices.size() > 0) {
                    JsonNode message = choices.get(0).get("message");
                    if (message != null && message.get("content") != null) {
                        return message.get("content").asText();
                    }
                }
                return "AI 返回数据格式异常，请稍后再试。";
            } else {
                return "AI 服务暂时不可用（状态码：" + response.statusCode() + "），请稍后再试。";
            }
        } catch (Exception e) {
            return "AI 分析服务异常：" + e.getMessage() + "，请稍后再试。";
        }
    }
}
