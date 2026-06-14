package com.atwang.admin.controller;

import com.atwang.admin.common.R;
import com.atwang.admin.dto.*;
import com.atwang.admin.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public R<DashboardDTO> getDashboard() {
        return R.success(statisticsService.getDashboardData());
    }

    @GetMapping("/statistics/sales-trend")
    public R<List<SalesStatsDTO>> getSalesTrend(@RequestParam(defaultValue = "7") Integer days) {
        return R.success(statisticsService.getSalesTrend(days));
    }

    @GetMapping("/statistics/category-sales")
    public R<List<CategorySalesDTO>> getCategorySales() {
        return R.success(statisticsService.getCategorySales());
    }

    @GetMapping("/statistics/top-products")
    public R<List<ProductStatsDTO>> getTopProducts(@RequestParam(defaultValue = "10") Integer limit) {
        return R.success(statisticsService.getTopProducts(limit));
    }
}
