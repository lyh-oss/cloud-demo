package com.atwang.order.controller;

import com.atwang.order.common.R;
import com.atwang.order.dto.CreateOrderDTO;
import com.atwang.order.dto.OrderVO;
import com.atwang.order.dto.RefundDTO;
import com.atwang.order.dto.RefundVO;
import com.atwang.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public R<OrderVO> createOrder(@RequestBody CreateOrderDTO dto) {
        OrderVO order = orderService.createOrder(dto);
        return R.success("创建订单成功", order);
    }

    @GetMapping
    public R<Page<OrderVO>> getUserOrders(
            @RequestParam Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<OrderVO> orders = orderService.getUserOrders(userId, status, page, size);
        return R.success(orders);
    }

    @GetMapping("/{orderId}")
    public R<OrderVO> getOrderDetail(@PathVariable Long orderId, @RequestParam Long userId) {
        OrderVO order = orderService.getOrderById(orderId, userId);
        return R.success(order);
    }

    @PutMapping("/{orderId}/cancel")
    public R<Void> cancelOrder(@PathVariable Long orderId, @RequestParam Long userId) {
        orderService.cancelOrder(orderId, userId);
        return R.success("取消订单成功", null);
    }

    @PutMapping("/{orderId}/confirm")
    public R<Void> confirmOrder(@PathVariable Long orderId, @RequestParam Long userId) {
        orderService.confirmOrder(orderId, userId);
        return R.success("确认收货成功", null);
    }

    @PutMapping("/{orderId}/pay")
    public R<Void> payOrder(@PathVariable Long orderId, @RequestParam Long userId) {
        orderService.payOrder(orderId, userId);
        return R.success("支付成功", null);
    }

    @PostMapping("/{orderId}/refund")
    public R<Void> applyRefund(@PathVariable Long orderId, @RequestParam Long userId, @RequestBody RefundDTO dto) {
        orderService.applyRefund(orderId, userId, dto);
        return R.success("申请退款成功", null);
    }

    @GetMapping("/{orderId}/refund")
    public R<RefundVO> getRefundInfo(@PathVariable Long orderId) {
        RefundVO refund = orderService.getRefundByOrderId(orderId);
        return R.success(refund);
    }
}