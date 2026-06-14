package com.atwang.admin.feign;

import com.atwang.admin.common.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "service-user")
public interface UserFeignClient {

    @GetMapping("/api/statistics/users/count")
    R<Long> getUserCount();

    @GetMapping("/api/statistics/users/today-count")
    R<Long> getTodayNewUserCount();
}
