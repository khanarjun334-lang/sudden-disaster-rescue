package com.niit.qgj.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 邮箱服务实现类
 * 使用Spring Mail发送邮件，Redis存储验证码
 */
@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    // 验证码有效期（分钟）
    private static final long CODE_EXPIRE_MINUTES = 5;
    // 发送间隔（秒）
    private static final long SEND_INTERVAL_SECONDS = 60;
    // Redis key前缀
    private static final String CODE_KEY_PREFIX = "email:code:";
    private static final String SEND_TIME_KEY_PREFIX = "email:send_time:";

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${spring.mail.username:noreply@example.com}")
    private String fromEmail;

    @Value("${app.name:SDR突发灾害救援系统}")
    private String appName;

    @Override
    public boolean sendVerificationCode(String email, String scene) {
        if (email == null || email.trim().isEmpty()) {
            log.warn("邮箱地址为空");
            return false;
        }

        if (!canSendCode(email)) {
            log.warn("发送验证码过于频繁: {}", email);
            return false;
        }

        // 生成6位数字验证码
        String code = generateCode();
        String subject = getSubjectByScene(scene);
        String content = getContentByScene(scene, code);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject(subject);
            message.setText(content);
            mailSender.send(message);

            // 存储验证码到Redis
            String codeKey = CODE_KEY_PREFIX + email;
            String sendTimeKey = SEND_TIME_KEY_PREFIX + email;
            redisTemplate.opsForValue().set(codeKey, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
            redisTemplate.opsForValue().set(sendTimeKey, String.valueOf(System.currentTimeMillis()), SEND_INTERVAL_SECONDS, TimeUnit.SECONDS);

            log.info("验证码发送成功: {} -> {}", email, code);
            return true;
        } catch (Exception e) {
            log.error("发送验证码失败: {}", email, e);
            return false;
        }
    }

    @Override
    public boolean verifyCode(String email, String code) {
        if (email == null || code == null || email.trim().isEmpty() || code.trim().isEmpty()) {
            return false;
        }

        String codeKey = CODE_KEY_PREFIX + email;
        String storedCode = redisTemplate.opsForValue().get(codeKey);

        if (storedCode != null && storedCode.equals(code.trim())) {
            // 验证成功后删除验证码
            redisTemplate.delete(codeKey);
            log.info("验证码验证成功: {}", email);
            return true;
        }

        log.warn("验证码验证失败: {}", email);
        return false;
    }

    @Override
    public boolean sendNotification(String email, String subject, String content) {
        if (email == null || email.trim().isEmpty()) {
            log.warn("邮箱地址为空");
            return false;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject(subject);
            message.setText(content);
            mailSender.send(message);

            log.info("通知邮件发送成功: {} - {}", email, subject);
            return true;
        } catch (Exception e) {
            log.error("发送通知邮件失败: {}", email, e);
            return false;
        }
    }

    @Override
    public boolean canSendCode(String email) {
        String sendTimeKey = SEND_TIME_KEY_PREFIX + email;
        return !Boolean.TRUE.equals(redisTemplate.hasKey(sendTimeKey));
    }

    /**
     * 生成6位数字验证码
     */
    private String generateCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    /**
     * 根据场景获取邮件主题
     */
    private String getSubjectByScene(String scene) {
        switch (scene) {
            case "register":
                return "【" + appName + "】注册验证码";
            case "reset_password":
                return "【" + appName + "】重置密码验证码";
            case "bind":
                return "【" + appName + "】绑定邮箱验证码";
            default:
                return "【" + appName + "】验证码";
        }
    }

    /**
     * 根据场景获取邮件内容
     */
    private String getContentByScene(String scene, String code) {
        String action;
        switch (scene) {
            case "register":
                action = "注册账号";
                break;
            case "reset_password":
                action = "重置密码";
                break;
            case "bind":
                action = "绑定邮箱";
                break;
            default:
                action = "验证";
        }
        return String.format(
            "您好！\n\n您正在%s，验证码为：%s\n\n验证码有效期为%d分钟，请勿泄露给他人。\n\n如非本人操作，请忽略此邮件。\n\n%s",
            action, code, CODE_EXPIRE_MINUTES, appName
        );
    }
}
