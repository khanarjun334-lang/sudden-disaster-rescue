package com.niit.qgj.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
public class SmsSendRequest {
    @NotBlank
    private String countryCode; // 如 +86

    @NotBlank
    @Pattern(regexp = "^[0-9]{5,20}$")
    private String phone;
}