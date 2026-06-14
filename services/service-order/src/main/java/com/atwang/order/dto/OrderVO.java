package com.atwang.order.dto;

import com.atwang.order.bean.Order;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderVO {

    private Long id;
    private String orderNo;
    private Long userId;
    private String status;
    private String statusText;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal paymentAmount;
    private String paymentMethod;
    private String paymentMethodText;
    private LocalDateTime paymentTime;
    private String deliveryCompany;
    private String deliveryNo;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OrderItemVO> items;

    public static OrderVO fromOrder(Order order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setStatus(order.getStatus());
        vo.setStatusText(getStatusText(order.getStatus()));
        vo.setTotalAmount(order.getTotalAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setPaymentAmount(order.getPaymentAmount());
        vo.setPaymentMethod(order.getPaymentMethod());
        vo.setPaymentMethodText(getPaymentMethodText(order.getPaymentMethod()));
        vo.setPaymentTime(order.getPaymentTime());
        vo.setDeliveryCompany(order.getDeliveryCompany());
        vo.setDeliveryNo(order.getDeliveryNo());
        vo.setReceiverName(order.getReceiverName());
        vo.setReceiverPhone(order.getReceiverPhone());
        vo.setReceiverAddress(order.getReceiverAddress());
        vo.setRemark(order.getRemark());
        vo.setCreatedAt(order.getCreatedAt());
        vo.setUpdatedAt(order.getUpdatedAt());
        return vo;
    }

    private static String getStatusText(String status) {
        if (status == null) return "";
        return switch (status) {
            case "pending_pay" -> "待支付";
            case "pending_deliver" -> "待发货";
            case "pending_receive" -> "待收货";
            case "completed" -> "已完成";
            case "cancelled" -> "已取消";
            case "refunding" -> "退款中";
            default -> status;
        };
    }

    private static String getPaymentMethodText(String method) {
        if (method == null) return "";
        return switch (method) {
            case "alipay" -> "支付宝";
            case "wechat" -> "微信支付";
            case "simulate" -> "模拟支付";
            default -> method;
        };
    }
}