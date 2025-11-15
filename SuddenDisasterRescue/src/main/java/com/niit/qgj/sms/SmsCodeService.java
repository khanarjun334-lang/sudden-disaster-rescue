package com.niit.qgj.sms;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简易短信验证码服务：优先使用 Redis，否则回退到内存存储。
 */
@Service
public class SmsCodeService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Map<String, String> MEMORY = new ConcurrentHashMap<>();

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    @Autowired(required = false)
    private SmsProvider smsProvider;

    @Value("${sms.key-prefix:sms:code:}")
    private String keyPrefix;

    @Value("${sms.ttl-seconds:300}")
    private long ttlSeconds;

    @Value("${sms.cooldown-seconds:60}")
    private long cooldownSeconds;

    @Value("${sms.daily-limit:10}")
    private int dailyLimit;

    public void sendCode(String countryCode, String phone) {
        // 限流：若不可发送则抛出异常，调用方应在 Controller 中返回 429
        if (!canSend(countryCode, phone)) {
            throw new IllegalStateException("sms.too_frequent");
        }
        String key = key(countryCode, phone);
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        // TODO: 集成第三方短信服务商发送 code
        // 这里只是生成并保存验证码，不实际发送
        save(key, code, Duration.ofSeconds(ttlSeconds));
        // 调用实际短信发送（如果配置可用）
        if (smsProvider != null) {
            try { smsProvider.sendCode(countryCode, phone, code); } catch (Exception ignored) {}
        }
        // 标记发送冷却期 & 计数
        markCooldown(countryCode, phone);
        incrementDailyCount(countryCode, phone);
    }

    public void sendCode(String countryCode, String phone, String scene) {
        if (!canSend(countryCode, phone)) { throw new IllegalStateException("sms.too_frequent"); }
        String key = key(countryCode, phone);
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        save(key, code, Duration.ofSeconds(ttlSeconds));
        if (smsProvider != null) {
            try { smsProvider.sendCodeScene(scene, countryCode, phone, code); } catch (Exception ignored) {}
        }
        markCooldown(countryCode, phone);
        incrementDailyCount(countryCode, phone);
    }

    public boolean verifyCode(String countryCode, String phone, String code) {
        String key = key(countryCode, phone);
        String saved = get(key);
        boolean ok = StringUtils.hasText(saved) && saved.equals(code);
        if (ok) {
            delete(key);
        }
        return ok;
    }

    private String key(String cc, String p) { return keyPrefix + cc + p; }

    private String cooldownKey(String cc, String p) { return keyPrefix + "cooldown:" + cc + p; }
    private String dailyKey(String cc, String p) { return keyPrefix + "daily:" + cc + p + ":" + LocalDate.now(); }

    private void save(String key, String code, Duration ttl) {
        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(key, code, ttl);
        } else {
            MEMORY.put(key, code);
            // 简单过期：不实现定时清理，真实场景建议使用 Redis
        }
    }

    private String get(String key) {
        if (redisTemplate != null) {
            return redisTemplate.opsForValue().get(key);
        }
        return MEMORY.get(key);
    }

    private void delete(String key) {
        if (redisTemplate != null) {
            redisTemplate.delete(key);
        } else {
            MEMORY.remove(key);
        }
    }

    public boolean canSend(String cc, String p) {
        String cKey = cooldownKey(cc, p);
        String dKey = dailyKey(cc, p);
        if (redisTemplate != null) {
            boolean cooling = Boolean.TRUE.equals(redisTemplate.hasKey(cKey));
            String cntStr = redisTemplate.opsForValue().get(dKey);
            int cnt = 0;
            try { cnt = cntStr != null ? Integer.parseInt(cntStr) : 0; } catch (NumberFormatException ignored) {}
            return !cooling && cnt < dailyLimit;
        } else {
            Long coolTs = MEMORY_COOLDOWN.get(cKey);
            long now = System.currentTimeMillis();
            boolean cooling = coolTs != null && (now - coolTs) < cooldownSeconds * 1000L;
            int cnt = MEMORY_DAILY.getOrDefault(dKey, 0);
            return !cooling && cnt < dailyLimit;
        }
    }

    private static final Map<String, Long> MEMORY_COOLDOWN = new ConcurrentHashMap<>();
    private static final Map<String, Integer> MEMORY_DAILY = new ConcurrentHashMap<>();

    private void markCooldown(String cc, String p) {
        String cKey = cooldownKey(cc, p);
        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(cKey, "1", Duration.ofSeconds(cooldownSeconds));
        } else {
            MEMORY_COOLDOWN.put(cKey, System.currentTimeMillis());
        }
    }

    private void incrementDailyCount(String cc, String p) {
        String dKey = dailyKey(cc, p);
        if (redisTemplate != null) {
            redisTemplate.opsForValue().increment(dKey, 1);
            // 设置 1 天过期，避免永久积累
            redisTemplate.expire(dKey, Duration.ofDays(1));
        } else {
            MEMORY_DAILY.merge(dKey, 1, Integer::sum);
        }
    }
}