package com.atwang.cart.service;

import com.atwang.cart.dto.CartItemDTO;
import com.atwang.cart.dto.CartListVO;

public interface CartService {

    void addItem(Long userId, CartItemDTO dto);

    void updateQuantity(Long userId, Long cartItemId, Integer quantity);

    void deleteItem(Long userId, Long cartItemId);

    void deleteItems(Long userId, java.util.List<Long> cartItemIds);

    void toggleSelect(Long userId, Long cartItemId);

    void toggleSelectAll(Long userId, boolean selected);

    CartListVO getCartList(Long userId);

    void clearCart(Long userId);
}
