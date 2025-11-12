package com.niit.qgj.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class SmsLoginRequest extends SmsSendRequest {
    @NotBlank
    @Size(min = 4, max = 8)
    private String code;
}