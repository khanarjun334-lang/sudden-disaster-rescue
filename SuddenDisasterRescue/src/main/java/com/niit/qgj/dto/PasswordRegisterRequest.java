package com.niit.qgj.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PasswordRegisterRequest {
    @NotBlank
    private String username;
    private String nickname;
    private String phone;
    private String email;
    @NotBlank
    private String password;
}