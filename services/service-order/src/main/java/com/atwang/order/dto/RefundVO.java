package com.atwang.order.dto;

import com.atwang.order.bean.Refund;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RefundVO {

    private Long id;
    private Long orderId;
    private Long userId;
    private String reason;
    private String status;
    private String statusText;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;

    public static RefundVO fromRefund(Refund refund) {
        RefundVO vo = new RefundVO();
        vo.setId(refund.getId());
        vo.setOrderId(refund.getOrderId());
        vo.setUserId(refund.getUserId());
        vo.setReason(refund.getReason());
        vo.setStatus(refund.getStatus());
        vo.setStatusText(getStatusText(refund.getStatus()));
        vo.setAmount(refund.getAmount());
        vo.setCreatedAt(refund.getCreatedAt());
        vo.setProcessedAt(refund.getProcessedAt());
        return vo;
    }

    private static String getStatusText(String status) {
        if (status == null) return "";
        return switch (status) {
            case "pending" -> "待处理";
            case "approved" -> "已同意";
            case "rejected" -> "已拒绝";
            default -> status;
        };
    }
}