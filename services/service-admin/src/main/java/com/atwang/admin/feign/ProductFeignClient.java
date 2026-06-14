package com.atwang.admin.feign;

import com.atwang.admin.common.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "service-product")
public interface ProductFeignClient {

    @GetMapping("/api/statistics/products/count")
    R<Long> getProductCount();

    @GetMapping("/api/statistics/products/low-stock-count")
    R<Long> getLowStockCount();

    @GetMapping("/api/statistics/products/top-selling")
    R<List<Map<String, Object>>> getTopSellingProducts(@RequestParam(defaultValue = "10") Integer limit);

    @GetMapping("/api/statistics/products/category-sales")
    R<List<Map<String, Object>>> getCategorySales();
}
