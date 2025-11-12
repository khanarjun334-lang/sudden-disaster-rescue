package com.niit.qgj.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class WechatLoginRequest {
    @NotBlank
    private String jsCode;
}

