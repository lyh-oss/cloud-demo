package com.atwang.user.controller;

import com.atwang.user.common.R;
import com.atwang.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics/users")
public class StatisticsController {

    @Autowired
    private UserService userService;

    @GetMapping("/count")
    public R<Long> getUserCount() {
        return R.success(userService.countUsers());
    }

    @GetMapping("/today-count")
    public R<Long> getTodayNewUserCount() {
        return R.success(userService.countTodayNewUsers());
    }
}
