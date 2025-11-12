package com.niit.qgj.sms;

import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AliyunSmsProvider implements SmsProvider {
    private static final Logger log = LoggerFactory.getLogger(AliyunSmsProvider.class);

    @Value("${aliyun.sms.region-id:cn-hangzhou}")
    private String regionId;

    @Value("${aliyun.sms.access-key-id:}")
    private String accessKeyId;

    @Value("${aliyun.sms.access-key-secret:}")
    private String accessKeySecret;

    @Value("${aliyun.sms.sign-name:}")
    private String signName;

    @Value("${aliyun.sms.template-code:}")
    private String templateCode;

    @Value("${aliyun.sms.code-param-name:code}")
    private String codeParamName;

    @Override
    public void sendCode(String countryCode, String phone, String code) {
        // 缺少配置则跳过发送（开发环境允许运行）
        if (!StringUtils.hasText(accessKeyId) || !StringUtils.hasText(accessKeySecret)
                || !StringUtils.hasText(signName) || !StringUtils.hasText(templateCode)) {
            return;
        }
        String destPhone = normalizeNumber(countryCode, phone);
        try {
            DefaultProfile profile = DefaultProfile.getProfile(regionId, accessKeyId, accessKeySecret);
            IAcsClient client = new DefaultAcsClient(profile);

            CommonRequest request = new CommonRequest();
            request.setMethod(MethodType.POST);
            request.setDomain("dysmsapi.aliyuncs.com");
            request.setVersion("2017-05-25");
            request.setAction("SendSms");
            request.putQueryParameter("RegionId", regionId);
            request.putQueryParameter("PhoneNumbers", destPhone);
            request.putQueryParameter("SignName", signName);
            request.putQueryParameter("TemplateCode", templateCode);
            String templateParam = String.format("{\"%s\":\"%s\"}", codeParamName, code);
            request.putQueryParameter("TemplateParam", templateParam);

            CommonResponse response = client.getCommonResponse(request);
            String data = response.getData();
            if (data == null || !data.contains("\"Code\":\"OK\"")) {
                log.warn("Aliyun SMS send failed: {}", data);
            }
        } catch (Exception ignored) {
            // 发送失败不影响后续流程，可在生产环境接入日志与告警
            log.warn("Aliyun SMS send exception", ignored);
        }
    }

    private String normalizeNumber(String cc, String phone) {
        if (StringUtils.hasText(cc)) {
            String c = cc.startsWith("+") ? cc.substring(1) : cc;
            if ("86".equals(c)) {
                // 国内短信使用纯本地号码
                return phone;
            }
            // 国际短信产品需要完整国际号码，这里简单拼接
            return cc + phone;
        }
        return phone;
    }
}