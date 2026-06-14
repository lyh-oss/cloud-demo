package com.atwang.product.service;

import com.alibaba.fastjson.JSON;
import com.atwang.product.bean.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ProductCacheService {

    private static final Logger logger = LoggerFactory.getLogger(ProductCacheService.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String PRODUCT_KEY_PREFIX = "product:";
    private static final String PRODUCT_LIST_KEY_PREFIX = "product:list:";
    private static final String CATEGORY_PRODUCTS_KEY_PREFIX = "category:products:";

    private static final long PRODUCT_TTL = 1;
    private static final long LIST_TTL = 30;
    private static final long CATEGORY_TTL = 1;

    public Product getProductById(Long productId) {
        String key = PRODUCT_KEY_PREFIX + productId;
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                try {
                    return JSON.parseObject(JSON.toJSONString(value), Product.class);
                } catch (Exception e) {
                    logger.warn("Redis反序列化失败: {}", e.getMessage());
                    return null;
                }
            }
        } catch (Exception e) {
            logger.warn("Redis获取商品缓存失败，降级到数据库: {}", e.getMessage());
        }
        return null;
    }

    public void cacheProduct(Product product) {
        String key = PRODUCT_KEY_PREFIX + product.getId();
        try {
            redisTemplate.opsForValue().set(key, product, PRODUCT_TTL, TimeUnit.HOURS);
        } catch (Exception e) {
            logger.warn("Redis缓存商品失败: {}", e.getMessage());
        }
    }

    public void deleteProductCache(Long productId) {
        String key = PRODUCT_KEY_PREFIX + productId;
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            logger.warn("Redis删除商品缓存失败: {}", e.getMessage());
        }
    }

    public List<Product> getProductsByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        return null;
    }

    public Object getCategoryProducts(Long categoryId, Integer pageNum, Integer pageSize) {
        String key = CATEGORY_PRODUCTS_KEY_PREFIX + categoryId + ":" + pageNum + ":" + pageSize;
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            logger.warn("Redis获取分类商品缓存失败，降级到数据库: {}", e.getMessage());
            return null;
        }
    }

    public void cacheCategoryProducts(Long categoryId, Integer pageNum, Integer pageSize, Object data) {
        String key = CATEGORY_PRODUCTS_KEY_PREFIX + categoryId + ":" + pageNum + ":" + pageSize;
        try {
            redisTemplate.opsForValue().set(key, data, CATEGORY_TTL, TimeUnit.HOURS);
        } catch (Exception e) {
            logger.warn("Redis缓存分类商品失败: {}", e.getMessage());
        }
    }

    public void deleteCategoryProductsCache(Long categoryId) {
        String pattern = CATEGORY_PRODUCTS_KEY_PREFIX + categoryId + ":*";
        deleteByPattern(pattern);
    }

    public void cacheProductList(String cacheKey, Object data) {
        String key = PRODUCT_LIST_KEY_PREFIX + cacheKey;
        try {
            redisTemplate.opsForValue().set(key, data, LIST_TTL, TimeUnit.MINUTES);
        } catch (Exception e) {
            logger.warn("Redis缓存商品列表失败: {}", e.getMessage());
        }
    }

    public Object getProductList(String cacheKey) {
        String key = PRODUCT_LIST_KEY_PREFIX + cacheKey;
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            logger.warn("Redis获取商品列表缓存失败，降级到数据库: {}", e.getMessage());
            return null;
        }
    }

    public void deleteAllProductListCache() {
        String pattern = PRODUCT_LIST_KEY_PREFIX + "*";
        deleteByPattern(pattern);
    }

    public void clearAllProductCache() {
        deleteAllProductListCache();
    }

    private void deleteByPattern(String pattern) {
        try {
            redisTemplate.delete(redisTemplate.keys(pattern));
        } catch (Exception e) {
            logger.warn("Redis删除缓存失败: {}", e.getMessage());
        }
    }
}
