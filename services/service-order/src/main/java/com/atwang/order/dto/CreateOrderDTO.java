package com.atwang.order.dto;

import lombok.Data;

import java.util.List;

@Data
public class CreateOrderDTO {

    private Long userId;

    private Long addressId;

    private List<OrderItemRequest> items;

    private String paymentMethod;

    private String remark;

    @Data
    public static class OrderItemRequest {
        private Long productId;
        private Long skuId;
        private Integer quantity;
    }
}