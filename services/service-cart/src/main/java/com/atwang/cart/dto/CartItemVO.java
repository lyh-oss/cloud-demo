package com.atwang.cart.dto;

import com.atwang.product.bean.CartItem;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemVO {

    private Long id;
    private Long productId;
    private Long skuId;
    private Integer quantity;
    private Integer selected;
    private String productName;
    private String mainImage;
    private BigDecimal price;
    private BigDecimal subtotal;

    public static CartItemVO fromCartItem(CartItem cartItem) {
        CartItemVO vo = new CartItemVO();
        vo.setId(cartItem.getId());
        vo.setProductId(cartItem.getProductId());
        vo.setSkuId(cartItem.getSkuId());
        vo.setQuantity(cartItem.getQuantity());
        vo.setSelected(cartItem.getSelected());
        return vo;
    }
}
