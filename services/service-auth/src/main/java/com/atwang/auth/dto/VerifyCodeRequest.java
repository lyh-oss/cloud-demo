package com.atwang.auth.dto;

import lombok.Data;

@Data
public class VerifyCodeRequest {
    private String email;
    private String type;
}