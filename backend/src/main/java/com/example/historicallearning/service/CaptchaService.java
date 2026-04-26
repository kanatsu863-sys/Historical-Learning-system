package com.example.historicallearning.service;

import cn.hutool.captcha.CircleCaptcha;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CaptchaService {

    private static final long EXPIRE_MS = 5 * 60 * 1000;

    private final ConcurrentHashMap<String, CaptchaEntry> cache = new ConcurrentHashMap<>();

    public Map<String, String> generateCaptcha() {
        cleanExpired();

        CircleCaptcha captcha = new CircleCaptcha(130, 48, 4, 5);
        String code = captcha.getCode();
        String key = UUID.randomUUID().toString().replace("-", "");
        String base64 = Base64.getEncoder().encodeToString(captcha.getImageBytes());

        cache.put(key, new CaptchaEntry(code.toUpperCase(), System.currentTimeMillis()));

        Map<String, String> result = new HashMap<>();
        result.put("captchaKey", key);
        result.put("captchaImage", "data:image/png;base64," + base64);
        return result;
    }

    public boolean verify(String captchaKey, String captchaCode) {
        if (captchaKey == null || captchaCode == null) {
            return false;
        }
        CaptchaEntry entry = cache.remove(captchaKey);
        if (entry == null) {
            return false;
        }
        if (System.currentTimeMillis() - entry.timestamp > EXPIRE_MS) {
            return false;
        }
        return entry.code.equalsIgnoreCase(captchaCode.trim());
    }

    private void cleanExpired() {
        long now = System.currentTimeMillis();
        cache.entrySet().removeIf(e -> now - e.getValue().timestamp > EXPIRE_MS);
    }

    private static class CaptchaEntry {
        final String code;
        final long timestamp;

        CaptchaEntry(String code, long timestamp) {
            this.code = code;
            this.timestamp = timestamp;
        }
    }
}
