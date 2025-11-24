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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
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

    @Value("${aliyun.sms.templates.login:}")
    private String templateLogin;

    @Value("${aliyun.sms.templates.rebind:}")
    private String templateRebind;

    @Value("${aliyun.sms.templates.notify:}")
    private String templateNotify;

    @Autowired(required = false)
    private Environment env;

    @Value("${aliyun.sms.param-max-length.default:0}")
    private int defaultParamMaxLength;

    @Value("${aliyun.sms.param-max-length.content:35}")
    private int contentParamMaxLength;

    @Value("${aliyun.sms.param-max-length.title:12}")
    private int titleParamMaxLength;

    @Value("${aliyun.sms.param-max-length.summary:35}")
    private int summaryParamMaxLength;

    @Value("${aliyun.sms.notify-has-variables:false}")
    private boolean notifyHasVariables;

    @Override
    public void sendCode(String countryCode, String phone, String code) {
        // 缺少配置则跳过发送（开发环境允许运行）
        String tmpl = StringUtils.hasText(templateCode) ? templateCode : templateLogin;
        if (!StringUtils.hasText(accessKeyId) || !StringUtils.hasText(accessKeySecret)
                || !StringUtils.hasText(signName) || !StringUtils.hasText(tmpl)) {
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
            request.putQueryParameter("TemplateCode", tmpl);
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

    @Override
    public void sendCodeScene(String scene, String countryCode, String phone, String code) {
        String sc = (scene == null ? "" : scene.trim().toLowerCase());
        String tmpl;
        if ("rebind".equals(sc) || "change_phone".equals(sc) || "bind_phone".equals(sc)) {
            tmpl = StringUtils.hasText(templateRebind) ? templateRebind : templateCode;
        } else {
            tmpl = StringUtils.hasText(templateLogin) ? templateLogin : templateCode;
        }
        sendByTemplate(countryCode, phone, tmpl, java.util.Collections.singletonMap(codeParamName, code));
    }

    @Override
    public void sendTemplateMessage(String countryCode, String phone, String templateCode, java.util.Map<String, String> params) {
        String tmpl = StringUtils.hasText(templateCode) ? templateCode : templateNotify;
        sendByTemplate(countryCode, phone, tmpl, params);
    }

    @Override
    public void sendTemplateByAlias(String alias, String countryCode, String phone, java.util.Map<String, String> params) {
        String a = alias == null ? "" : alias.trim();
        String tm = env != null ? env.getProperty("aliyun.sms.templates." + a) : null;
        String tmpl = org.springframework.util.StringUtils.hasText(tm) ? tm : templateNotify;
        java.util.Map<String, String> p = notifyHasVariables ? params : null;
        sendByTemplate(countryCode, phone, tmpl, p);
    }

    @Override
    public boolean sendTemplateByAliasWithResult(String alias, String countryCode, String phone, java.util.Map<String, String> params) {
        String a = alias == null ? "" : alias.trim();
        String tm = env != null ? env.getProperty("aliyun.sms.templates." + a) : null;
        String tmpl = org.springframework.util.StringUtils.hasText(tm) ? tm : templateNotify;
        java.util.Map<String, String> p = notifyHasVariables ? params : null;
        return sendByTemplateWithResult(countryCode, phone, tmpl, p);
    }

    private void sendByTemplate(String countryCode, String phone, String tmpl, java.util.Map<String, String> params) {
        sendByTemplateWithResult(countryCode, phone, tmpl, params);
    }

    private boolean sendByTemplateWithResult(String countryCode, String phone, String tmpl, java.util.Map<String, String> params) {
        if (!StringUtils.hasText(accessKeyId) || !StringUtils.hasText(accessKeySecret)
                || !StringUtils.hasText(signName) || !StringUtils.hasText(tmpl)) {
            log.warn("Aliyun SMS configuration incomplete: ak? {} sk? {} sign? {} tmpl? {}",
                    StringUtils.hasText(accessKeyId), StringUtils.hasText(accessKeySecret), StringUtils.hasText(signName), StringUtils.hasText(tmpl));
            return false;
        }
        String destPhone = normalizeNumber(countryCode, phone);
        try {
            DefaultProfile profile = DefaultProfile.getProfile(regionId, accessKeyId, accessKeySecret);
            IAcsClient client = new DefaultAcsClient(profile);

            java.util.Map<String, String> safeParams = clampParams(params);

            CommonRequest request1 = new CommonRequest();
            request1.setMethod(MethodType.POST);
            request1.setDomain("dysmsapi.aliyuncs.com");
            request1.setVersion("2017-05-25");
            request1.setAction("SendSms");
            request1.putQueryParameter("RegionId", regionId);
            request1.putQueryParameter("PhoneNumbers", destPhone);
            request1.putQueryParameter("SignName", signName);
            request1.putQueryParameter("TemplateCode", tmpl);
            if (safeParams != null && !safeParams.isEmpty()) {
                String templateParam = toJson(safeParams);
                request1.putQueryParameter("TemplateParam", templateParam);
            }

            CommonResponse response1 = client.getCommonResponse(request1);
            String data1 = response1.getData();
            if (data1 != null && data1.contains("\"Code\":\"OK\"")) {
                log.info("Aliyun SMS sent OK: tmpl={} phone={}", tmpl, destPhone);
                return true;
            }

            boolean paramErr = data1 != null && (data1.contains("TEMPLATE_PARAMS_ILLEGAL") || data1.contains("TemplateParam") || data1.contains("PARAMS_ILLEGAL"));
            if (paramErr) {
                CommonRequest request2 = new CommonRequest();
                request2.setMethod(MethodType.POST);
                request2.setDomain("dysmsapi.aliyuncs.com");
                request2.setVersion("2017-05-25");
                request2.setAction("SendSms");
                request2.putQueryParameter("RegionId", regionId);
                request2.putQueryParameter("PhoneNumbers", destPhone);
                request2.putQueryParameter("SignName", signName);
                request2.putQueryParameter("TemplateCode", tmpl);
                CommonResponse response2 = client.getCommonResponse(request2);
                String data2 = response2.getData();
                if (data2 != null && data2.contains("\"Code\":\"OK\"")) {
                    return true;
                }
                log.warn("Aliyun SMS send failed: {}", data2);
                return false;
            }
            log.warn("Aliyun SMS send failed: {}", data1);
            return false;
        } catch (Exception ignored) {
            log.warn("Aliyun SMS send exception", ignored);
            return false;
        }
    }

    private String toJson(java.util.Map<String, String> m) {
        if (m == null || m.isEmpty()) return "{}";
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (java.util.Map.Entry<String, String> e : m.entrySet()) {
            if (!first) sb.append(',');
            sb.append('\"').append(e.getKey()).append('\"').append(':').append('\"').append(safe(e.getValue())).append('\"');
            first = false;
        }
        sb.append('}');
        return sb.toString();
    }

    private java.util.Map<String, String> clampParams(java.util.Map<String, String> src) {
        java.util.Map<String, String> out = new java.util.HashMap<>();
        if (src == null) return out;
        for (java.util.Map.Entry<String, String> e : src.entrySet()) {
            String k = e.getKey(); String v = e.getValue()==null?"":e.getValue();
            int limit = resolveMaxLen(k);
            if (limit > 0 && v.length() > limit) {
                v = v.substring(0, limit);
            }
            out.put(k, v);
        }
        return out;
    }

    private int resolveMaxLen(String key) {
        int limit = 0;
        if (env != null) {
            String p = env.getProperty("aliyun.sms.param-max-length." + key);
            if (p != null && !p.isEmpty()) {
                try { limit = Integer.parseInt(p); } catch (NumberFormatException ignored) {}
            }
        }
        if (limit <= 0 && "content".equals(key)) limit = contentParamMaxLength;
        if (limit <= 0 && "title".equals(key)) limit = titleParamMaxLength;
        if (limit <= 0 && "summary".equals(key)) limit = summaryParamMaxLength;
        if (limit <= 0) limit = defaultParamMaxLength;
        return limit;
    }

    private String safe(String v) {
        if (v == null) return "";
        return v.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String normalizeNumber(String cc, String phone) {
        String raw = phone == null ? "" : phone.trim();
        String digits = raw.replaceAll("\\D", "");
        if (StringUtils.hasText(cc)) {
            String c = cc.startsWith("+") ? cc.substring(1) : cc;
            if ("86".equals(c)) {
                return digits;
            }
            return c + digits;
        }
        if (digits.startsWith("86") && digits.length() > 2) {
            return digits.substring(2);
        }
        return digits;
    }
}
