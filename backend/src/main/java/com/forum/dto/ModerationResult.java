package com.forum.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModerationResult {

    /** 是否通过 */
    private boolean approved;

    /** 是否需要人工复审 */
    private boolean needReview;

    /** 拒绝原因 / 风险类别 */
    private String reason;

    /** 风险类别：politics/porn/violence/ad/spam/harassment/normal */
    private String category;

    /** 风险分值 0-1 */
    private Double score;

    public static ModerationResult approve() {
        return new ModerationResult(true, false, "内容合规", "normal", 0.0);
    }

    public static ModerationResult reject(String reason, String category, Double score) {
        return new ModerationResult(false, false, reason, category, score);
    }

    public static ModerationResult review(String reason, String category, Double score) {
        return new ModerationResult(false, true, reason, category, score);
    }
}
