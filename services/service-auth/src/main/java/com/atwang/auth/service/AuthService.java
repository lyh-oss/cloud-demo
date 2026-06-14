package com.atwang.auth.service;

import com.atwang.auth.dto.LoginResponse;
import com.atwang.user.bean.User;

import java.util.Map;

public interface AuthService {
    LoginResponse login(String email, String password);
    User register(String email, String password, String verifyCode);
    LoginResponse adminLogin(String username, String password);
    void logout();
    void sendVerifyCode(String email, String type);
    void resetPassword(String email, String verifyCode, String newPassword);
    Map<String, Object> getCurrentUser();
}