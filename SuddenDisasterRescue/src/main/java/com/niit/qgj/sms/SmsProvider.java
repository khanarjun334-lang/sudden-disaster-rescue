package com.niit.qgj.sms;

public interface SmsProvider {
    /**
     * 发送验证码到目标手机号。
     * @param countryCode 国家区号，如 +86
     * @param phone 本地号码，如 13800000000
     * @param code 六位验证码
     */
    void sendCode(String countryCode, String phone, String code);
}