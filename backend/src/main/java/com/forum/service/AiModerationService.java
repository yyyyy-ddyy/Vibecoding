package com.forum.service;

import com.forum.dto.ModerationResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * AI 内容审核服务
 * 支持两种模式：
 *  1. mock = true  : 基于敏感词库的本地模拟审核（无需联网，便于开发测试）
 *  2. mock = false : 调用 OpenAI Moderation API（生产环境推荐）
 */
@Slf4j
@Service
public class AiModerationService {

    @Value("${ai.moderation.mock:true}")
    private boolean mock;

    @Value("${ai.moderation.api-url:https://api.openai.com/v1/moderations}")
    private String apiUrl;

    @Value("${ai.moderation.api-key:}")
    private String apiKey;

    // 模拟审核敏感词
    private static final List<String> POLITICS_KEYWORDS = Arrays.asList(
            "反动", "颠覆国家", "分裂国家", "恐怖主义", "邪教"
    );
    private static final List<String> PORN_KEYWORDS = Arrays.asList(
            "色情", "裸聊", "一夜情", "约炮", "卖淫", "黄片"
    );
    private static final List<String> VIOLENCE_KEYWORDS = Arrays.asList(
            "杀人", "自杀", "砍人", "爆炸物", "制毒"
    );
    private static final List<String> AD_KEYWORDS = Arrays.asList(
            "微商", "代购", "兼职日结", "高仿", "色情服务"
    );
    private static final List<String> SPAM_KEYWORDS = Arrays.asList(
            "加微信", "加我vx", "点击链接", "http://", "https://", "www."
    );

    /**
     * 审核内容
     */
    public ModerationResult moderate(String title, String content) {
        if (!mock) {
            return callRemoteApi(title, content);
        }
        return mockModerate(title, content);
    }

    /**
     * 模拟审核
     */
    private ModerationResult mockModerate(String title, String content) {
        String text = (title + " " + content).toLowerCase();
        log.debug("AI mock moderating text: {}", text.substring(0, Math.min(100, text.length())));

        // 政治敏感
        for (String kw : POLITICS_KEYWORDS) {
            if (text.contains(kw)) {
                return ModerationResult.reject("包含政治敏感内容", "politics", 0.98);
            }
        }
        // 色情
        for (String kw : PORN_KEYWORDS) {
            if (text.contains(kw)) {
                return ModerationResult.reject("包含色情低俗内容", "porn", 0.95);
            }
        }
        // 暴力
        for (String kw : VIOLENCE_KEYWORDS) {
            if (text.contains(kw)) {
                return ModerationResult.reject("包含暴力危险内容", "violence", 0.93);
            }
        }
        // 广告
        for (String kw : AD_KEYWORDS) {
            if (text.contains(kw)) {
                return ModerationResult.reject("包含广告营销内容", "ad", 0.85);
            }
        }
        // 垃圾/外链
        int linkCount = 0;
        for (String kw : SPAM_KEYWORDS) {
            if (text.contains(kw)) {
                linkCount++;
            }
        }
        if (linkCount >= 2) {
            return ModerationResult.review("疑似外链推广", "spam", 0.7);
        }
        if (linkCount == 1 && text.length() < 50) {
            return ModerationResult.review("内容过短且包含链接", "spam", 0.6);
        }
        // 内容过短
        if (content.length() < 5) {
            return ModerationResult.review("内容过短", "low_quality", 0.5);
        }
        return ModerationResult.approve();
    }

    /**
     * 调用 OpenAI Moderation API（使用 HttpURLConnection，Java 8 兼容）
     */
    private ModerationResult callRemoteApi(String title, String content) {
        try {
            java.net.URL url = new java.net.URL(apiUrl);
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);

            String body = String.format(
                    "{\"model\":\"omni-moderation-latest\",\"input\":\"%s\"}",
                    escape((title + "\n" + content))
            );

            try (java.io.OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes("UTF-8"));
            }

            int code = conn.getResponseCode();
            java.io.InputStream is = (code >= 200 && code < 300)
                    ? conn.getInputStream() : conn.getErrorStream();
            StringBuilder sb = new StringBuilder();
            try (java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(is, "UTF-8"))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
            }
            String response = sb.toString();

            if (code != 200) {
                log.error("Moderation API error: status={}, body={}", code, response);
                return ModerationResult.review("AI审核服务异常，转人工审核", "system", 0.5);
            }

            return parseOpenAiResponse(response);
        } catch (Exception e) {
            log.error("Call moderation API failed", e);
            return ModerationResult.review("AI审核调用失败，转人工审核", "system", 0.5);
        }
    }

    private ModerationResult parseOpenAiResponse(String json) {
        // 简化处理：使用简单的字符串查找，避免引入 Jackson 额外解析
        boolean flagged = json.contains("\"flagged\":true");
        if (flagged) {
            String category = "unknown";
            if (json.contains("\"sexual\":true")) category = "porn";
            else if (json.contains("\"violence\":true")) category = "violence";
            else if (json.contains("\"hate\":true")) category = "hate";
            else if (json.contains("\"self-harm\":true")) category = "self_harm";
            return ModerationResult.reject("内容违规", category, 0.9);
        }
        return ModerationResult.approve();
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " ");
    }
}
