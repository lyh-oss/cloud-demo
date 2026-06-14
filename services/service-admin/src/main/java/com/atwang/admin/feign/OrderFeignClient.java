package com.atwang.admin.feign;

import com.atwang.admin.common.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "service-order")
public interface OrderFeignClient {

    @GetMapping("/api/statistics/orders/count")
    R<Long> getOrderCount();

    @GetMapping("/api/statistics/orders/total-sales")
    R<Double> getTotalSales();

    @GetMapping("/api/statistics/orders/today-count")
    R<Long> getTodayOrderCount();

    @GetMapping("/api/statistics/orders/today-sales")
    R<Double> getTodaySales();

    @GetMapping("/api/statistics/orders/pending-count")
    R<Long> getPendingOrderCount();

    @GetMapping("/api/statistics/orders/refunding-count")
    R<Long> getRefundingCount();

    @GetMapping("/api/statistics/orders/sales-trend")
    R<List<Map<String, Object>>> getSalesTrend(@RequestParam(defaultValue = "7") Integer days);
}
