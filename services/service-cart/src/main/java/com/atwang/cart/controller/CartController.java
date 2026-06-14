package com.atwang.cart.controller;

import com.atwang.cart.common.R;
import com.atwang.cart.dto.CartItemDTO;
import com.atwang.cart.dto.CartListVO;
import com.atwang.cart.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public R<CartListVO> getCartList(@RequestParam Long userId) {
        CartListVO cartList = cartService.getCartList(userId);
        return R.success(cartList);
    }

    @PostMapping("/items")
    public R<Void> addItem(@RequestParam Long userId, @RequestBody CartItemDTO dto) {
        cartService.addItem(userId, dto);
        return R.success("添加购物车成功", null);
    }

    @PutMapping("/items/{cartItemId}/quantity")
    public R<Void> updateQuantity(
            @RequestParam Long userId,
            @PathVariable Long cartItemId,
            @RequestParam Integer quantity) {
        cartService.updateQuantity(userId, cartItemId, quantity);
        return R.success("修改数量成功", null);
    }

    @DeleteMapping("/items/{cartItemId}")
    public R<Void> deleteItem(@RequestParam Long userId, @PathVariable Long cartItemId) {
        cartService.deleteItem(userId, cartItemId);
        return R.success("删除商品成功", null);
    }

    @DeleteMapping("/items")
    public R<Void> deleteItems(@RequestParam Long userId, @RequestBody List<Long> cartItemIds) {
        cartService.deleteItems(userId, cartItemIds);
        return R.success("删除商品成功", null);
    }

    @PutMapping("/items/{cartItemId}/selected")
    public R<Void> toggleSelect(@RequestParam Long userId, @PathVariable Long cartItemId) {
        cartService.toggleSelect(userId, cartItemId);
        return R.success("切换选中状态成功", null);
    }

    @PutMapping("/selected")
    public R<Void> toggleSelectAll(@RequestParam Long userId, @RequestParam Boolean selected) {
        cartService.toggleSelectAll(userId, selected);
        return R.success("切换全选状态成功", null);
    }

    @DeleteMapping
    public R<Void> clearCart(@RequestParam Long userId) {
        cartService.clearCart(userId);
        return R.success("清空购物车成功", null);
    }

    @GetMapping("/checkout")
    public R<CartListVO> getCheckoutCart(@RequestParam Long userId) {
        CartListVO cartList = cartService.getCartList(userId);
        return R.success(cartList);
    }
}
