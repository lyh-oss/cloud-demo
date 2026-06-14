package com.atwang.product.service.impl;

import com.atwang.product.bean.Favorite;
import com.atwang.product.repository.FavoriteRepository;
import com.atwang.product.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Override
    @Transactional
    public Favorite addFavorite(Long userId, Long productId) {
        if (existsByUserIdAndProductId(userId, productId)) {
            return favoriteRepository.findByUserIdAndProductId(userId, productId).orElse(null);
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        return favoriteRepository.save(favorite);
    }

    @Override
    @Transactional
    public void removeFavorite(Long userId, Long productId) {
        favoriteRepository.deleteByUserIdAndProductId(userId, productId);
    }

    @Override
    public boolean isFavorite(Long userId, Long productId) {
        return favoriteRepository.existsByUserIdAndProductId(userId, productId);
    }

    @Override
    public Page<Favorite> getFavoritesByUser(Long userId, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return favoriteRepository.findByUserId(userId, pageable);
    }

    @Override
    public List<Favorite> getAllFavoritesByUser(Long userId) {
        return favoriteRepository.findByUserId(userId);
    }

    private boolean existsByUserIdAndProductId(Long userId, Long productId) {
        return favoriteRepository.existsByUserIdAndProductId(userId, productId);
    }
}