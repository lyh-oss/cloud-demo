package com.atwang.order.controller;

import com.atwang.order.annotation.PermissionConstants;
import com.atwang.order.annotation.RequiresPermission;
import com.atwang.order.common.R;
import com.atwang.order.dto.OrderVO;
import com.atwang.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
@RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.ORDER_MANAGER}, logical = "OR")
public class OrderAdminController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.ORDER_VIEW}, logical = "OR")
    public R<Page<OrderVO>> getAllOrders(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<OrderVO> orders = orderService.getAllOrders(keyword, status, page, size);
        return R.success(orders);
    }

    @GetMapping("/{orderId}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.ORDER_VIEW}, logical = "OR")
    public R<OrderVO> getOrderDetail(@PathVariable Long orderId) {
        OrderVO order = orderService.getOrderByIdForAdmin(orderId);
        return R.success(order);
    }

    @PutMapping("/{orderId}/status")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.ORDER_EDIT}, logical = "OR")
    public R<Void> updateOrderStatus(@PathVariable Long orderId, @RequestParam String status) {
        orderService.updateOrderStatus(orderId, status);
        return R.success("修改订单状态成功", null);
    }

    @PutMapping("/{orderId}/deliver")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.ORDER_DELIVER}, logical = "OR")
    public R<Void> deliverOrder(
            @PathVariable Long orderId,
            @RequestParam String deliveryCompany,
            @RequestParam String deliveryNo) {
        orderService.deliverOrder(orderId, deliveryCompany, deliveryNo);
        return R.success("发货成功", null);
    }

    @PutMapping("/{orderId}/cancel")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.ORDER_EDIT}, logical = "OR")
    public R<Void> cancelOrder(@PathVariable Long orderId) {
        orderService.updateOrderStatus(orderId, "cancelled");
        return R.success("取消订单成功", null);
    }

    @PutMapping("/refunds/{refundId}/approve")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.ORDER_REFUND}, logical = "OR")
    public R<Void> approveRefund(@PathVariable Long refundId) {
        orderService.processRefund(refundId, true);
        return R.success("同意退款成功", null);
    }

    @PutMapping("/refunds/{refundId}/reject")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.ORDER_REFUND}, logical = "OR")
    public R<Void> rejectRefund(@PathVariable Long refundId) {
        orderService.processRefund(refundId, false);
        return R.success("拒绝退款成功", null);
    }

    @GetMapping("/export")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.ORDER_MANAGER}, logical = "OR")
    public ResponseEntity<byte[]> exportOrders() {
        byte[] data = orderService.exportOrders();
        String filename = "orders_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", encodedFilename);
        headers.add("Access-Control-Expose-Headers", "Content-Disposition");

        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }

    @PostMapping("/batch/update-status")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.ORDER_EDIT}, logical = "OR")
    public R<Void> batchUpdateStatus(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Long> orderIds = (List<Long>) request.get("orderIds");
        String status = (String) request.get("status");
        for (Long orderId : orderIds) {
            orderService.updateOrderStatus(orderId, status);
        }
        return R.success("批量更新订单状态成功", null);
    }

    @PostMapping("/batch/deliver")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.ORDER_DELIVER}, logical = "OR")
    public R<Void> batchDeliver(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Long> orderIds = (List<Long>) request.get("orderIds");
        String deliveryCompany = (String) request.get("deliveryCompany");
        String deliveryNo = (String) request.get("deliveryNo");
        for (Long orderId : orderIds) {
            orderService.deliverOrder(orderId, deliveryCompany, deliveryNo);
        }
        return R.success("批量发货成功", null);
    }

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
