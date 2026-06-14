package com.atwang.order.service;

import com.atwang.order.dto.CreateOrderDTO;
import com.atwang.order.dto.OrderVO;
import com.atwang.order.dto.RefundDTO;
import com.atwang.order.dto.RefundVO;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface OrderService {

    OrderVO createOrder(CreateOrderDTO dto);

    OrderVO getOrderById(Long orderId, Long userId);

    Page<OrderVO> getUserOrders(Long userId, String status, int page, int size);

    void cancelOrder(Long orderId, Long userId);

    void confirmOrder(Long orderId, Long userId);

    void payOrder(Long orderId, Long userId);

    void applyRefund(Long orderId, Long userId, RefundDTO dto);

    RefundVO getRefundByOrderId(Long orderId);

    void deliverOrder(Long orderId, String deliveryCompany, String deliveryNo);

    void processRefund(Long refundId, boolean approve);

    Page<OrderVO> getAllOrders(String keyword, String status, int page, int size);

    OrderVO getOrderByIdForAdmin(Long orderId);

    void updateOrderStatus(Long orderId, String status);

    byte[] exportOrders();

    long countOrders();

    double getTotalSales();

    long getTodayOrderCount();

    double getTodaySales();

    long countByStatus(String status);

    List<Map<String, Object>> getSalesTrend(Integer days);
}
