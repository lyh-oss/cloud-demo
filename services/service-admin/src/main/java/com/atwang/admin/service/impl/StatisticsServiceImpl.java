package com.atwang.admin.service.impl;

import com.atwang.admin.common.R;
import com.atwang.admin.dto.*;
import com.atwang.admin.feign.OrderFeignClient;
import com.atwang.admin.feign.ProductFeignClient;
import com.atwang.admin.feign.UserFeignClient;
import com.atwang.admin.service.StatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsServiceImpl.class);

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private ProductFeignClient productFeignClient;

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public DashboardDTO getDashboardData() {
        DashboardDTO dto = new DashboardDTO();

        try {
            R<Long> result = userFeignClient.getUserCount();
            logger.info("User count result: code={}, data={}", result.getCode(), result.getData());
            dto.setTotalUsers(result.getData());
        } catch (Exception e) {
            logger.error("Error getting user count: {}", e.getMessage(), e);
            dto.setTotalUsers(0L);
        }

        try {
            R<Long> result = productFeignClient.getProductCount();
            logger.info("Product count result: code={}, data={}", result.getCode(), result.getData());
            dto.setTotalProducts(result.getData());
        } catch (Exception e) {
            logger.error("Error getting product count: {}", e.getMessage(), e);
            dto.setTotalProducts(0L);
        }

        try {
            R<Long> result = orderFeignClient.getOrderCount();
            logger.info("Order count result: code={}, data={}", result.getCode(), result.getData());
            dto.setTotalOrders(result.getData());
        } catch (Exception e) {
            logger.error("Error getting order count: {}", e.getMessage(), e);
            dto.setTotalOrders(0L);
        }

        try {
            Double sales = orderFeignClient.getTotalSales().getData();
            dto.setTotalSales(sales != null ? BigDecimal.valueOf(sales) : BigDecimal.ZERO);
        } catch (Exception e) {
            dto.setTotalSales(BigDecimal.ZERO);
        }

        try {
            dto.setTodayOrders(orderFeignClient.getTodayOrderCount().getData());
        } catch (Exception e) {
            dto.setTodayOrders(0L);
        }

        try {
            Double todaySales = orderFeignClient.getTodaySales().getData();
            dto.setTodaySales(todaySales != null ? BigDecimal.valueOf(todaySales) : BigDecimal.ZERO);
        } catch (Exception e) {
            dto.setTodaySales(BigDecimal.ZERO);
        }

        try {
            dto.setTodayNewUsers(userFeignClient.getTodayNewUserCount().getData());
        } catch (Exception e) {
            dto.setTodayNewUsers(0L);
        }

        try {
            dto.setPendingOrders(orderFeignClient.getPendingOrderCount().getData());
        } catch (Exception e) {
            dto.setPendingOrders(0L);
        }

        try {
            dto.setPendingRefunds(orderFeignClient.getRefundingCount().getData());
        } catch (Exception e) {
            dto.setPendingRefunds(0L);
        }

        try {
            dto.setLowStockProducts(productFeignClient.getLowStockCount().getData());
        } catch (Exception e) {
            dto.setLowStockProducts(0L);
        }

        return dto;
    }

    @Override
    public List<SalesStatsDTO> getSalesTrend(Integer days) {
        if (days == null || days <= 0) {
            days = 7;
        }

        List<SalesStatsDTO> result = new ArrayList<>();

        try {
            List<Map<String, Object>> dataList = orderFeignClient.getSalesTrend(days).getData();
            if (dataList != null) {
                for (Map<String, Object> item : dataList) {
                    SalesStatsDTO dto = new SalesStatsDTO();
                    Object dateObj = item.get("date");
                    if (dateObj != null) {
                        dto.setDate(LocalDateTime.parse(dateObj.toString()));
                    }
                    Object salesObj = item.get("sales");
                    if (salesObj != null) {
                        dto.setSales(new BigDecimal(salesObj.toString()));
                    }
                    Object orderCountObj = item.get("orderCount");
                    if (orderCountObj != null) {
                        dto.setOrderCount(((Number) orderCountObj).longValue());
                    }
                    result.add(dto);
                }
            }
        } catch (Exception e) {
            LocalDateTime now = LocalDateTime.now();
            for (int i = days - 1; i >= 0; i--) {
                SalesStatsDTO dto = new SalesStatsDTO();
                dto.setDate(now.minusDays(i));
                dto.setSales(BigDecimal.ZERO);
                dto.setOrderCount(0L);
                result.add(dto);
            }
        }

        return result;
    }

    @Override
    public List<CategorySalesDTO> getCategorySales() {
        List<CategorySalesDTO> result = new ArrayList<>();

        try {
            List<Map<String, Object>> dataList = productFeignClient.getCategorySales().getData();
            if (dataList != null) {
                for (Map<String, Object> item : dataList) {
                    CategorySalesDTO dto = new CategorySalesDTO();
                    Object categoryIdObj = item.get("categoryId");
                    if (categoryIdObj != null) {
                        dto.setCategoryId(((Number) categoryIdObj).longValue());
                    }
                    Object categoryNameObj = item.get("categoryName");
                    if (categoryNameObj != null) {
                        dto.setCategoryName(categoryNameObj.toString());
                    }
                    Object salesCountObj = item.get("salesCount");
                    if (salesCountObj != null) {
                        dto.setSalesCount(((Number) salesCountObj).longValue());
                    }
                    Object totalAmountObj = item.get("totalAmount");
                    if (totalAmountObj != null) {
                        dto.setTotalAmount(new BigDecimal(totalAmountObj.toString()));
                    }
                    result.add(dto);
                }
            }
        } catch (Exception e) {
            // ignore
        }

        return result;
    }

    @Override
    public List<ProductStatsDTO> getTopProducts(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }

        List<ProductStatsDTO> result = new ArrayList<>();

        try {
            List<Map<String, Object>> dataList = productFeignClient.getTopSellingProducts(limit).getData();
            if (dataList != null) {
                for (Map<String, Object> item : dataList) {
                    ProductStatsDTO dto = new ProductStatsDTO();
                    Object productIdObj = item.get("productId");
                    if (productIdObj != null) {
                        dto.setProductId(((Number) productIdObj).longValue());
                    }
                    Object productNameObj = item.get("productName");
                    if (productNameObj != null) {
                        dto.setProductName(productNameObj.toString());
                    }
                    Object salesCountObj = item.get("salesCount");
                    if (salesCountObj != null) {
                        dto.setSalesCount(((Number) salesCountObj).longValue());
                    }
                    Object totalAmountObj = item.get("totalAmount");
                    if (totalAmountObj != null) {
                        dto.setTotalAmount(new BigDecimal(totalAmountObj.toString()));
                    }
                    result.add(dto);
                }
            }
        } catch (Exception e) {
            // ignore
        }

        return result;
    }
}
