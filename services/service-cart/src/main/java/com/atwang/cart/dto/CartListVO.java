package com.atwang.cart.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartListVO {

    private List<CartItemVO> items;
    private BigDecimal totalPrice;
    private Integer totalCount;
    private Integer selectedCount;
    private BigDecimal selectedTotal;
    private Boolean allSelected;
}
