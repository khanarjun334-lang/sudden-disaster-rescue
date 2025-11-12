package com.niit.qgj.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PasswordLoginRequest {
    @NotBlank
    private String login; // 用户名/手机号/邮箱
    @NotBlank
    private String password;
}