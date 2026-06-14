package com.atwang.user.controller;

import com.atwang.user.annotation.PermissionConstants;
import com.atwang.user.annotation.RequiresPermission;
import com.atwang.user.bean.User;
import com.atwang.user.common.R;
import com.atwang.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.USER_MANAGER}, logical = "OR")
public class AdminController {

    @Autowired
    private UserService userService;

    @GetMapping
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.USER_VIEW}, logical = "OR")
    public R<Page<User>> getUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<User> users = userService.searchUsers(keyword, pageNum, pageSize);
        return R.success(users);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.USER_VIEW}, logical = "OR")
    public R<User> getUserDetail(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            return R.error("用户不存在");
        }
        return R.success(user);
    }

    @PutMapping("/{id}/status")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.USER_EDIT}, logical = "OR")
    public R<User> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = userService.updateUserStatus(id, status);
        if (user == null) {
            return R.error("用户不存在");
        }
        return R.success(status == 1 ? "用户已启用" : "用户已禁用", user);
    }

    @GetMapping("/count")
    public R<Long> getUserCount() {
        return R.success(userService.countUsers());
    }

    @GetMapping("/today-count")
    public R<Long> getTodayNewUserCount() {
        return R.success(userService.countTodayNewUsers());
    }
}
