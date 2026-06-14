package com.atwang.auth.service.impl;

import com.atwang.auth.config.JwtUtil;
import com.atwang.auth.dto.LoginResponse;
import com.atwang.auth.repository.UserRepository;
import com.atwang.auth.service.AuthService;
import com.atwang.user.bean.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    private final Map<String, String> verifyCodes = new ConcurrentHashMap<>();

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("用户不存在");
        }
        
        User user = userOpt.get();
        if (!checkPassword(password, user.getPasswordHash())) {
            throw new RuntimeException("密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole());
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("email", user.getEmail());
        userInfo.put("username", user.getNickname());
        userInfo.put("phone", null);
        userInfo.put("avatar", user.getAvatar());
        
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserInfo(userInfo);
        return response;
    }
    
    private boolean checkPassword(String rawPassword, String storedPassword) {
        if (storedPassword == null || storedPassword.isEmpty()) {
            System.out.println("DEBUG: storedPassword is null or empty");
            return false;
        }
        
        System.out.println("DEBUG: rawPassword length: " + rawPassword.length());
        System.out.println("DEBUG: storedPassword length: " + storedPassword.length());
        System.out.println("DEBUG: storedPassword starts with $2a$: " + storedPassword.startsWith("$2a$"));
        System.out.println("DEBUG: storedPassword starts with $2b$: " + storedPassword.startsWith("$2b$"));
        System.out.println("DEBUG: storedPassword starts with $2y$: " + storedPassword.startsWith("$2y$"));
        System.out.println("DEBUG: storedPassword first 20 chars: " + (storedPassword.length() > 20 ? storedPassword.substring(0, 20) : storedPassword));
        
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            boolean result = passwordEncoder.matches(rawPassword, storedPassword);
            System.out.println("DEBUG: BCrypt match result: " + result);
            return result;
        } else {
            boolean result = storedPassword.equals(rawPassword);
            System.out.println("DEBUG: Plain text match result: " + result);
            return result;
        }
    }

    @Override
    public User register(String email, String password, String verifyCode) {
        System.out.println("========== 注册请求开始 ==========");
        System.out.println("注册请求 - 邮箱: " + email + ", 验证码: " + verifyCode);
        System.out.println("存储的验证码: " + verifyCodes.get(email));
        
        if (verifyCodes.get(email) == null) {
            System.out.println("验证码不存在，请先发送验证码!");
            throw new RuntimeException("请先获取验证码");
        }
        
        if (!verifyCode.equals(verifyCodes.get(email))) {
            System.out.println("验证码错误!");
            throw new RuntimeException("验证码错误");
        }
        
        if (userRepository.findByEmail(email).isPresent()) {
            System.out.println("用户已存在!");
            throw new RuntimeException("用户已存在");
        }

        System.out.println("开始创建用户对象...");
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setNickname(email.split("@")[0]);
        // role 和 status 会由 @PrePersist 自动设置
        
        System.out.println("准备保存用户到数据库...");
        User savedUser = userRepository.save(user);
        System.out.println("用户保存成功! 用户ID: " + savedUser.getId() + ", 邮箱: " + savedUser.getEmail());
        System.out.println("========== 注册请求结束 ==========");
        
        verifyCodes.remove(email);
        return savedUser;
    }

    @Override
    public LoginResponse adminLogin(String username, String password) {
        Optional<User> userOpt;
        
        if (username.contains("@")) {
            userOpt = userRepository.findByEmail(username);
        } else {
            userOpt = userRepository.findByNickname(username);
        }
        
        if (userOpt.isEmpty()) {
            throw new RuntimeException("管理员不存在");
        }
        
        User user = userOpt.get();
        
        if (!"admin".equals(user.getRole()) && !"super_admin".equals(user.getRole())) {
            throw new RuntimeException("该用户不是管理员");
        }
        
        if (user.getStatus() != 1) {
            throw new RuntimeException("管理员账号已被禁用");
        }
        
        if (!checkPassword(password, user.getPasswordHash())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole());
        
        Map<String, Object> adminInfo = new HashMap<>();
        adminInfo.put("id", user.getId());
        adminInfo.put("username", user.getNickname());
        adminInfo.put("email", user.getEmail());
        adminInfo.put("role", user.getRole());
        
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserInfo(adminInfo);
        return response;
    }

    @Override
    public void logout() {
    }

    @Override
    public void sendVerifyCode(String email, String type) {
        System.out.println("========== 发送验证码请求开始 ==========");
        System.out.println("邮箱: " + email + ", 类型: " + type);
        
        String code = String.format("%06d", new Random().nextInt(999999));
        verifyCodes.put(email, code);
        
        System.out.println("========================================");
        System.out.println("验证码已发送到: " + email);
        System.out.println("验证码是: " + code);
        System.out.println("========================================");
        System.out.println("========== 发送验证码请求结束 ==========");
        
        new Thread(() -> {
            try {
                Thread.sleep(5 * 60 * 1000);
                verifyCodes.remove(email);
                System.out.println("验证码已过期: " + email);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    @Override
    public void resetPassword(String email, String verifyCode, String newPassword) {
        if (!verifyCode.equals(verifyCodes.get(email))) {
            throw new RuntimeException("验证码错误");
        }
        
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("用户不存在");
        }
        
        User user = userOpt.get();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        verifyCodes.remove(email);
    }

    @Override
    public Map<String, Object> getCurrentUser() {
        return new HashMap<>();
    }
}
