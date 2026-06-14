package com.atwang.order.feign;

import com.atwang.order.common.R;
import com.atwang.product.bean.Address;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "service-user")
public interface UserFeignClient {

    @GetMapping("/api/addresses/{id}")
    R<Address> getAddressById(@PathVariable("id") Long id, @RequestParam("userId") Long userId);
}