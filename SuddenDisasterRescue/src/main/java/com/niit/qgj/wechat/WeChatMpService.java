package com.niit.qgj.wechat;

import com.niit.qgj.dto.WxSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class WeChatMpService {

    @Value("${wechat.mp.app-id:}")
    private String appId;

    @Value("${wechat.mp.secret:}")
    private String secret;

    private final RestTemplate restTemplate = new RestTemplate();

    public WxSession jscode2session(String jsCode) {
        String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appId, secret, jsCode
        );
        ResponseEntity<Map> resp = restTemplate.getForEntity(url, Map.class);
        Map body = resp.getBody();
        if (body == null) {
            throw new RuntimeException("wechat.exchange_failed");
        }
        Number errcode = (Number) body.get("errcode");
        if (errcode != null && errcode.intValue() != 0) {
            String errmsg = (String) body.getOrDefault("errmsg", "wechat.exchange_failed");
            throw new RuntimeException(errmsg);
        }
        String openId = (String) body.get("openid");
        String sessionKey = (String) body.get("session_key");
        String unionId = (String) body.get("unionid");
        if (!StringUtils.hasText(openId) || !StringUtils.hasText(sessionKey)) {
            throw new RuntimeException("wechat.exchange_failed");
        }
        WxSession s = new WxSession();
        s.setOpenId(openId);
        s.setSessionKey(sessionKey);
        s.setUnionId(unionId);
        return s;
    }

    
}
