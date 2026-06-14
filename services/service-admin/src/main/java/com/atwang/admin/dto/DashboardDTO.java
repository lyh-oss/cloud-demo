package com.atwang.admin.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DashboardDTO {
    private Long totalUsers;
    private Long totalProducts;
    private Long totalOrders;
    private BigDecimal totalSales;
    private Long todayOrders;
    private BigDecimal todaySales;
    private Long todayNewUsers;
    private Long pendingOrders;
    private Long pendingRefunds;
    private Long lowStockProducts;
}
