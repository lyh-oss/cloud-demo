package com.atwang.product.service;

import com.atwang.product.bean.Favorite;
import org.springframework.data.domain.Page;

import java.util.List;

public interface FavoriteService {

    Favorite addFavorite(Long userId, Long productId);

    void removeFavorite(Long userId, Long productId);

    boolean isFavorite(Long userId, Long productId);

    Page<Favorite> getFavoritesByUser(Long userId, Integer pageNum, Integer pageSize);

    List<Favorite> getAllFavoritesByUser(Long userId);
}