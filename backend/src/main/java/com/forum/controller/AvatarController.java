package com.forum.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

/**
 * 本地 SVG 头像生成（零外部依赖，离线可用）
 *
 * 设计思路：
 *  1. 对 seed（用户名/邮箱）做 hash 得到颜色索引
 *  2. 从 12 色调色板中选 2 种颜色（背景渐变）
 *  3. 渲染首字母到中心
 *  4. 可选：叠加简单几何装饰（点/圆环）
 *
 * 示例：
 *   <img src="/api/avatar/svg?seed=dream&size=200">
 */
@RestController
@RequestMapping("/avatar")
public class AvatarController {

    private static final String[] PALETTE = {
            "#667eea,#764ba2", // 紫
            "#f093fb,#f5576c", // 粉
            "#4facfe,#00f2fe", // 蓝青
            "#43e97b,#38f9d7", // 绿
            "#fa709a,#fee140", // 桃黄
            "#30cfd0,#330867", // 青紫
            "#a8edea,#fed6e3", // 淡粉
            "#ff9a9e,#fad0c4", // 珊瑚
            "#ffecd2,#fcb69f", // 橙
            "#84fab0,#8fd3f4", // 薄荷
            "#fccb90,#d57eeb", // 紫橙
            "#e0c3fc,#8ec5fc"  // 淡紫蓝
    };

    @GetMapping(value = "/svg", produces = "image/svg+xml;charset=UTF-8")
    public String svg(
            @RequestParam(defaultValue = "user") String seed,
            @RequestParam(defaultValue = "200") int size) {
        int s = Math.max(32, Math.min(512, size));
        long hash = fnv1a(seed);
        int colorIdx = (int) (Math.abs(hash) % PALETTE.length);
        int patternIdx = (int) (Math.abs(hash >>> 8) % 4);

        String[] colors = PALETTE[colorIdx].split(",");
        String c1 = colors[0];
        String c2 = colors[1];
        String initial = getInitial(seed);

        // 中心位置
        int cx = s / 2;
        int cy = s / 2;
        int radius = s / 2;

        // 字号
        int fontSize = s * 38 / 100;

        StringBuilder svg = new StringBuilder(s + 256);
        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(s)
                .append("\" height=\"").append(s).append("\" viewBox=\"0 0 ").append(s).append(' ').append(s).append("\">");

        // 渐变定义
        svg.append("<defs><linearGradient id=\"g\" x1=\"0%\" y1=\"0%\" x2=\"100%\" y2=\"100%\">")
                .append("<stop offset=\"0%\" stop-color=\"").append(c1).append("\"/>")
                .append("<stop offset=\"100%\" stop-color=\"").append(c2).append("\"/>")
                .append("</linearGradient></defs>");

        // 背景圆
        svg.append("<circle cx=\"").append(cx).append("\" cy=\"").append(cy)
                .append("\" r=\"").append(radius).append("\" fill=\"url(#g)\"/>");

        // 装饰图案（4 种随机样式）
        switch (patternIdx) {
            case 0: // 几个小圆点
                for (int i = 0; i < 4; i++) {
                    int x = (int) (((hash >>> (i * 4)) & 0xFF) / 255.0 * s * 0.7) + s / 8;
                    int y = (int) (((hash >>> (i * 4 + 8)) & 0xFF) / 255.0 * s * 0.7) + s / 8;
                    int r = s / 30 + 2;
                    svg.append("<circle cx=\"").append(x).append("\" cy=\"").append(y)
                            .append("\" r=\"").append(r).append("\" fill=\"rgba(255,255,255,0.18)\"/>");
                }
                break;
            case 1: // 内圈圆环
                int innerR = radius * 60 / 100;
                svg.append("<circle cx=\"").append(cx).append("\" cy=\"").append(cy)
                        .append("\" r=\"").append(innerR).append("\" fill=\"none\" stroke=\"rgba(255,255,255,0.25)\" stroke-width=\"")
                        .append(s / 50 + 1).append("\"/>");
                break;
            case 2: // 三角装饰
                for (int i = 0; i < 3; i++) {
                    double angle = i * 2 * Math.PI / 3 - Math.PI / 2;
                    int x = (int) (cx + Math.cos(angle) * radius * 0.65);
                    int y = (int) (cy + Math.sin(angle) * radius * 0.65);
                    int rr = s / 22 + 2;
                    svg.append("<circle cx=\"").append(x).append("\" cy=\"").append(y)
                            .append("\" r=\"").append(rr).append("\" fill=\"rgba(255,255,255,0.2)\"/>");
                }
                break;
            default: // 斜线
                svg.append("<line x1=\"0\" y1=\"").append(s).append("\" x2=\"").append(s)
                        .append("\" y2=\"0\" stroke=\"rgba(255,255,255,0.15)\" stroke-width=\"")
                        .append(s / 25 + 1).append("\"/>");
        }

        // 首字母
        svg.append("<text x=\"50%\" y=\"50%\" text-anchor=\"middle\" dominant-baseline=\"central\"")
                .append(" font-family=\"-apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif\"")
                .append(" font-weight=\"600\" font-size=\"").append(fontSize)
                .append("\" fill=\"#ffffff\">")
                .append(escape(initial))
                .append("</text>");

        svg.append("</svg>");
        return svg.toString();
    }

    /** FNV-1a 32-bit hash，避免引入 commons-codec */
    private long fnv1a(String s) {
        long h = 0x811c9dc5L;
        byte[] data = s.getBytes(StandardCharsets.UTF_8);
        for (byte b : data) {
            h ^= (b & 0xFF);
            h *= 0x01000193L;
        }
        return h;
    }

    /** 取首字符（中文/英文/数字都支持） */
    private String getInitial(String s) {
        if (s == null || s.isEmpty()) return "?";
        String trimmed = s.trim();
        // 取首字符（按 codePoint 兼容中文/表情）
        int cp = trimmed.codePointAt(0);
        if (Character.isLetterOrDigit(cp)) {
            return String.valueOf((char) cp).toUpperCase();
        }
        // 中文字符：取首字
        return trimmed.substring(0, 1);
    }

    private String escape(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
