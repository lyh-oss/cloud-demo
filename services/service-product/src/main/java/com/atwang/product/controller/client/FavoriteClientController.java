package com.atwang.product.controller.client;

import com.atwang.product.bean.Favorite;
import com.atwang.product.bean.Product;
import com.atwang.product.common.R;
import com.atwang.product.service.FavoriteService;
import com.atwang.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/client/favorites")
public class FavoriteClientController {

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private ProductService productService;

    @GetMapping("/user/{userId}")
    public R<Page<Favorite>> getFavoritesByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Favorite> favorites = favoriteService.getFavoritesByUser(userId, pageNum, pageSize);
        return R.success(favorites);
    }

    @GetMapping("/user/{userId}/products")
    public R<List<Product>> getFavoriteProducts(@PathVariable Long userId) {
        List<Favorite> favorites = favoriteService.getAllFavoritesByUser(userId);
        List<Long> productIds = favorites.stream()
                .map(Favorite::getProductId)
                .collect(Collectors.toList());
        List<Product> products = productService.getProductsByIds(productIds);
        return R.success(products);
    }

    @GetMapping("/user/{userId}/product/{productId}")
    public R<Map<String, Boolean>> isFavorite(@PathVariable Long userId, @PathVariable Long productId) {
        boolean isFavorite = favoriteService.isFavorite(userId, productId);
        return R.success(Map.of("isFavorite", isFavorite));
    }

    @PostMapping("/user/{userId}/product/{productId}")
    public R<Favorite> addFavorite(@PathVariable Long userId, @PathVariable Long productId) {
        Favorite favorite = favoriteService.addFavorite(userId, productId);
        return R.success("收藏成功", favorite);
    }

    @DeleteMapping("/user/{userId}/product/{productId}")
    public R<Void> removeFavorite(@PathVariable Long userId, @PathVariable Long productId) {
        favoriteService.removeFavorite(userId, productId);
        return R.success("取消收藏成功", null);
    }
}