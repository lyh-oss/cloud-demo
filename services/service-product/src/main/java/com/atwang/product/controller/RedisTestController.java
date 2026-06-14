package com.atwang.product.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/redis/test")
public class RedisTestController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 设置缓存
     */
    @PostMapping("/set")
    public Map<String, Object> set(@RequestParam String key, @RequestParam String value) {
        Map<String, Object> result = new HashMap<>();
        redisTemplate.opsForValue().set(key, value);
        result.put("success", true);
        result.put("message", "设置成功");
        result.put("key", key);
        result.put("value", value);
        return result;
    }

    /**
     * 获取缓存
     */
    @GetMapping("/get")
    public Map<String, Object> get(@RequestParam String key) {
        Map<String, Object> result = new HashMap<>();
        Object value = redisTemplate.opsForValue().get(key);
        result.put("success", true);
        result.put("key", key);
        result.put("value", value);
        result.put("exists", value != null);
        return result;
    }

    /**
     * 删除缓存
     */
    @DeleteMapping("/delete")
    public Map<String, Object> delete(@RequestParam String key) {
        Map<String, Object> result = new HashMap<>();
        Boolean deleted = redisTemplate.delete(key);
        result.put("success", true);
        result.put("deleted", deleted);
        result.put("key", key);
        return result;
    }

    /**
     * 查看所有缓存key
     */
    @GetMapping("/keys")
    public Map<String, Object> keys(@RequestParam(required = false, defaultValue = "*") String pattern) {
        Map<String, Object> result = new HashMap<>();
        Set<String> keys = redisTemplate.keys(pattern);
        result.put("success", true);
        result.put("count", keys != null ? keys.size() : 0);
        result.put("keys", keys);
        return result;
    }

    /**
     * 清空所有商品缓存
     */
    @DeleteMapping("/clear-products")
    public Map<String, Object> clearProductCache() {
        Map<String, Object> result = new HashMap<>();
        Set<String> productKeys = redisTemplate.keys("product:*");
        Set<String> listKeys = redisTemplate.keys("product:list:*");
        Set<String> categoryKeys = redisTemplate.keys("category:products:*");
        
        int deleted = 0;
        if (productKeys != null) {
            redisTemplate.delete(productKeys);
            deleted += productKeys.size();
        }
        if (listKeys != null) {
            redisTemplate.delete(listKeys);
            deleted += listKeys.size();
        }
        if (categoryKeys != null) {
            redisTemplate.delete(categoryKeys);
            deleted += categoryKeys.size();
        }
        
        result.put("success", true);
        result.put("deletedCount", deleted);
        return result;
    }
}
