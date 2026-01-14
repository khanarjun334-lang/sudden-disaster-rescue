package com.niit.qgj.email;

/**
 * 邮箱服务接口
 * 提供验证码发送、验证和通知发送功能
 */
public interface EmailService {

    /**
     * 发送验证码到指定邮箱
     * @param email 目标邮箱地址
     * @param scene 场景：register(注册)、reset_password(重置密码)、bind(绑定邮箱)
     * @return 是否发送成功
     */
    boolean sendVerificationCode(String email, String scene);

    /**
     * 验证邮箱验证码
     * @param email 邮箱地址
     * @param code 验证码
     * @return 是否验证通过
     */
    boolean verifyCode(String email, String code);

    /**
     * 发送通知邮件
     * @param email 目标邮箱地址
     * @param subject 邮件主题
     * @param content 邮件内容
     * @return 是否发送成功
     */
    boolean sendNotification(String email, String subject, String content);

    /**
     * 检查是否可以发送验证码（防止频繁发送）
     * @param email 邮箱地址
     * @return 是否可以发送
     */
    boolean canSendCode(String email);
}
