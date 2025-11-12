package com.niit.qgj.dto;

import lombok.Data;

@Data
public class WxSession {
    private String openId;
    private String sessionKey;
    private String unionId;
}