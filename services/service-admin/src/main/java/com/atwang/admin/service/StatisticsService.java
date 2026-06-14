package com.atwang.admin.service;

import com.atwang.admin.dto.*;

import java.util.List;

public interface StatisticsService {
    DashboardDTO getDashboardData();
    List<SalesStatsDTO> getSalesTrend(Integer days);
    List<CategorySalesDTO> getCategorySales();
    List<ProductStatsDTO> getTopProducts(Integer limit);
}
