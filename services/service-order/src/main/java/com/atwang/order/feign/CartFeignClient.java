package com.atwang.order.feign;

import com.atwang.order.common.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "service-cart")
public interface CartFeignClient {

    @DeleteMapping("/api/cart/items")
    R<Void> deleteItems(@RequestParam("userId") Long userId, List<Long> cartItemIds);
}