package com.atwang.user.service;

import com.atwang.user.bean.User;
import org.springframework.data.domain.Page;

public interface UserService {

    User getUserById(Long id);

    User getUserByEmail(String email);

    User updateUser(Long userId, String nickname, String avatar, String email);

    boolean updatePassword(Long userId, String oldPassword, String newPassword);

    User updateUserStatus(Long userId, Integer status);

    Page<User> searchUsers(String keyword, Integer pageNum, Integer pageSize);

    long countUsers();

    long countTodayNewUsers();
}
