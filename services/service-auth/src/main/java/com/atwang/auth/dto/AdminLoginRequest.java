package com.atwang.auth.dto;

import lombok.Data;

@Data
public class AdminLoginRequest {
    private String username;
    private String password;
}