package com.atwang.user.controller;

import com.atwang.user.bean.User;
import com.atwang.user.common.R;
import com.atwang.user.dto.PasswordUpdateDTO;
import com.atwang.user.dto.UserUpdateDTO;
import com.atwang.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    public R<User> getUserInfo(@RequestParam Long userId) {
        User user = userService.getUserById(userId);
        if (user == null) {
            return R.error("用户不存在");
        }
        return R.success(user);
    }

    @PutMapping("/me")
    public R<User> updateUserInfo(@RequestParam Long userId, @RequestBody UserUpdateDTO dto) {
        User user = userService.updateUser(userId, dto.getNickname(), dto.getAvatar(), dto.getEmail());
        if (user == null) {
            return R.error("更新失败，邮箱已被使用");
        }
        return R.success("更新成功", user);
    }

    @PutMapping("/me/password")
    public R<Void> updatePassword(@RequestParam Long userId, @RequestBody PasswordUpdateDTO dto) {
        boolean success = userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        if (!success) {
            return R.error("原密码不正确");
        }
        return R.success("密码修改成功", null);
    }
}