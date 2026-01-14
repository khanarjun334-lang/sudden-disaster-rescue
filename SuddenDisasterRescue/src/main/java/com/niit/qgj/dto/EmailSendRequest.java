package com.niit.qgj.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

/**
 * 发送邮箱验证码请求DTO
 */
@Data
public class EmailSendRequest {

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 场景：register(注册)、reset_password(重置密码)、bind(绑定邮箱)
     */
    private String scene = "register";
}
