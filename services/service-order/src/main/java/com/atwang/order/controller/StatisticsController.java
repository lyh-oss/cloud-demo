package com.atwang.order.controller;

import com.atwang.order.common.R;
import com.atwang.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics/orders")
public class StatisticsController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/count")
    public R<Long> getOrderCount() {
        return R.success(orderService.countOrders());
    }

    @GetMapping("/total-sales")
    public R<Double> getTotalSales() {
        return R.success(orderService.getTotalSales());
    }

    @GetMapping("/today-count")
    public R<Long> getTodayOrderCount() {
        return R.success(orderService.getTodayOrderCount());
    }

    @GetMapping("/today-sales")
    public R<Double> getTodaySales() {
        return R.success(orderService.getTodaySales());
    }

    @GetMapping("/pending-count")
    public R<Long> getPendingOrderCount() {
        return R.success(orderService.countByStatus("pending_deliver"));
    }

    @GetMapping("/refunding-count")
    public R<Long> getRefundingCount() {
        return R.success(orderService.countByStatus("refunding"));
    }

    @GetMapping("/sales-trend")
    public R<List<Map<String, Object>>> getSalesTrend(@RequestParam(defaultValue = "7") Integer days) {
        return R.success(orderService.getSalesTrend(days));
    }
}
