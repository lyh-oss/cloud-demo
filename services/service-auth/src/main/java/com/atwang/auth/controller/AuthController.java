package com.atwang.auth.controller;

import com.atwang.auth.common.R;
import com.atwang.auth.dto.*;
import com.atwang.auth.service.AuthService;

import com.atwang.user.bean.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<R<LoginResponse>> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(R.success(response));
    }

    @PostMapping("/register")
    public ResponseEntity<R<User>> register(@RequestBody RegisterRequest request) {
        User user = authService.register(request.getEmail(), request.getPassword(), request.getVerifyCode());
        return ResponseEntity.ok(R.success("注册成功", user));
    }

    @PostMapping("/admin/login")
    public ResponseEntity<R<LoginResponse>> adminLogin(@RequestBody AdminLoginRequest request) {
        LoginResponse response = authService.adminLogin(request.getUsername(), request.getPassword());
        return ResponseEntity.ok(R.success(response));
    }

    @PostMapping("/logout")
    public ResponseEntity<R<Void>> logout() {
        authService.logout();
        return ResponseEntity.ok(R.success(null));
    }

    @PostMapping("/send-verify-code")
    public ResponseEntity<R<Void>> sendVerifyCode(@RequestBody VerifyCodeRequest request) {
        authService.sendVerifyCode(request.getEmail(), request.getType());
        return ResponseEntity.ok(R.success("验证码已发送", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<R<Void>> resetPassword(@RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.getEmail(), request.getVerifyCode(), request.getNewPassword());
        return ResponseEntity.ok(R.success("密码重置成功", null));
    }

    @GetMapping("/current")
    public ResponseEntity<R<Map<String, Object>>> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> userInfo = new HashMap<>();
        
        if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof Long) {
            Long userId = (Long) authentication.getPrincipal();
            userInfo.put("userId", userId);
        }
        
        return ResponseEntity.ok(R.success(userInfo));
    }
}
