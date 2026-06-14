package com.atwang.cart.service.impl;

import com.atwang.cart.dto.CartItemDTO;
import com.atwang.cart.dto.CartItemVO;
import com.atwang.cart.dto.CartListVO;
import com.atwang.cart.feign.ProductFeignClient;
import com.atwang.cart.repository.CartItemRepository;
import com.atwang.cart.service.CartService;
import com.atwang.cart.common.R;
import com.atwang.product.bean.CartItem;
import com.atwang.product.bean.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductFeignClient productFeignClient;

    @Override
    @Transactional
    public void addItem(Long userId, CartItemDTO dto) {
        Long productId = dto.getProductId();
        Long skuId = dto.getSkuId();
        Integer quantity = dto.getQuantity() != null ? dto.getQuantity() : 1;

        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndProductIdAndSkuId(userId, productId, skuId);
        
        if (existingItem.isPresent()) {
            CartItem cartItem = existingItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            cartItemRepository.save(cartItem);
        } else {
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(productId);
            cartItem.setSkuId(skuId);
            cartItem.setQuantity(quantity);
            cartItem.setSelected(1);
            cartItemRepository.save(cartItem);
        }
    }

    @Override
    @Transactional
    public void updateQuantity(Long userId, Long cartItemId, Integer quantity) {
        if (quantity <= 0) {
            cartItemRepository.deleteById(cartItemId);
        } else {
            cartItemRepository.updateQuantity(cartItemId, quantity);
        }
    }

    @Override
    @Transactional
    public void deleteItem(Long userId, Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    @Override
    @Transactional
    public void deleteItems(Long userId, List<Long> cartItemIds) {
        cartItemRepository.deleteByIds(userId, cartItemIds);
    }

    @Override
    @Transactional
    public void toggleSelect(Long userId, Long cartItemId) {
        Optional<CartItem> optional = cartItemRepository.findById(cartItemId);
        if (optional.isPresent()) {
            CartItem cartItem = optional.get();
            cartItem.setSelected(cartItem.getSelected() == 1 ? 0 : 1);
            cartItemRepository.save(cartItem);
        }
    }

    @Override
    @Transactional
    public void toggleSelectAll(Long userId, boolean selected) {
        cartItemRepository.updateAllSelected(userId, selected ? 1 : 0);
    }

    @Override
    public CartListVO getCartList(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        
        if (cartItems.isEmpty()) {
            CartListVO emptyVO = new CartListVO();
            emptyVO.setItems(List.of());
            emptyVO.setTotalPrice(BigDecimal.ZERO);
            emptyVO.setTotalCount(0);
            emptyVO.setSelectedCount(0);
            emptyVO.setSelectedTotal(BigDecimal.ZERO);
            emptyVO.setAllSelected(false);
            return emptyVO;
        }

        List<Long> productIds = cartItems.stream()
                .map(CartItem::getProductId)
                .distinct()
                .collect(Collectors.toList());

        R<List<Product>> productsResponse = productFeignClient.getProductsByIds(productIds);
        Map<Long, Product> productMap = productsResponse.getData().stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<CartItemVO> itemVOs = cartItems.stream()
                .map(cartItem -> {
                    CartItemVO vo = CartItemVO.fromCartItem(cartItem);
                    Product product = productMap.get(cartItem.getProductId());
                    if (product != null) {
                        vo.setProductName(product.getName());
                        vo.setMainImage(product.getMainImage());
                        vo.setPrice(product.getPrice());
                        vo.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
                    }
                    return vo;
                })
                .filter(vo -> vo.getProductName() != null)
                .collect(Collectors.toList());

        BigDecimal totalPrice = itemVOs.stream()
                .map(CartItemVO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalCount = itemVOs.size();

        List<CartItemVO> selectedItems = itemVOs.stream()
                .filter(item -> item.getSelected() == 1)
                .collect(Collectors.toList());

        BigDecimal selectedTotal = selectedItems.stream()
                .map(CartItemVO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        boolean allSelected = itemVOs.stream().allMatch(item -> item.getSelected() == 1);

        CartListVO result = new CartListVO();
        result.setItems(itemVOs);
        result.setTotalPrice(totalPrice);
        result.setTotalCount(totalCount);
        result.setSelectedCount(selectedItems.size());
        result.setSelectedTotal(selectedTotal);
        result.setAllSelected(allSelected);

        return result;
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}
