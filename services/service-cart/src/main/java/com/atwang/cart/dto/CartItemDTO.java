package com.atwang.cart.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemDTO {

    private Long productId;
    private Long skuId;
    private Integer quantity;
}
