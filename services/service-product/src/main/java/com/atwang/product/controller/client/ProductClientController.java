package com.atwang.product.controller.client;

import com.atwang.product.bean.Favorite;
import com.atwang.product.bean.Product;
import com.atwang.product.common.R;
import com.atwang.product.dto.ProductSearchDTO;
import com.atwang.product.repository.ProductRepository;
import com.atwang.product.service.FavoriteService;
import com.atwang.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/client/products")
public class ProductClientController {

    private final ProductService productService;
    private final FavoriteService favoriteService;
    private final ProductRepository productRepository;

    public ProductClientController(ProductService productService,
                                    FavoriteService favoriteService,
                                    ProductRepository productRepository) {
        this.productService = productService;
        this.favoriteService = favoriteService;
        this.productRepository = productRepository;
    }

    // 热门搜索关键词
    private static final List<String> HOT_SEARCH_KEYWORDS = Arrays.asList(
        "连衣裙", "运动鞋", "蓝牙耳机", "智能手表", "护肤套装", "双肩包", "零食大礼包", "手机壳"
    );

    @GetMapping("/{id}")
    public R<Product> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product != null && product.getStatus() == 1) {
            return R.success(product);
        }
        return R.error("商品不存在");
    }

    @GetMapping("/category/{categoryId}")
    public R<Page<Product>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Product> products = productService.getProductsByCategory(categoryId, pageNum, pageSize);
        return R.success(products);
    }

    @GetMapping("/search")
    public R<Page<Product>> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        ProductSearchDTO searchDTO = new ProductSearchDTO();
        searchDTO.setKeyword(keyword);
        searchDTO.setCategoryId(categoryId);
        searchDTO.setSortBy(sortBy);
        searchDTO.setSortOrder(sortOrder);
        searchDTO.setPageNum(pageNum);
        searchDTO.setPageSize(pageSize);
        
        Page<Product> products = productService.searchProducts(searchDTO);
        return R.success(products);
    }

    @GetMapping("/batch")
    public R<List<Product>> getProductsByIds(@RequestParam List<Long> ids) {
        List<Product> products = productService.getProductsByIds(ids);
        return R.success(products);
    }

    // 获取首页数据
    @GetMapping("/home")
    public R<Map<String, Object>> getHomeData(HttpServletRequest request) {
        Map<String, Object> data = new HashMap<>();
        Long userId = (Long) request.getAttribute("userId");

        // 1. 今日推荐：最新上架的12个商品
        ProductSearchDTO recommendDTO = new ProductSearchDTO();
        recommendDTO.setPageNum(1);
        recommendDTO.setPageSize(12);
        recommendDTO.setSortBy("createdAt");
        recommendDTO.setSortOrder("desc");
        Page<Product> recommendProducts = productService.searchProducts(recommendDTO);
        data.put("recommendProducts", recommendProducts.getContent());

        // 2. 热销商品：销量最高的12个商品
        ProductSearchDTO hotDTO = new ProductSearchDTO();
        hotDTO.setPageNum(1);
        hotDTO.setPageSize(12);
        hotDTO.setSortBy("salesCount");
        hotDTO.setSortOrder("desc");
        Page<Product> hotProducts = productService.searchProducts(hotDTO);
        data.put("hotProducts", hotProducts.getContent());

        // 3. 猜你喜欢：基于收藏推荐同分类商品，无收藏则用销量兜底
        List<Product> guessLikeProducts = getRecommendProductsForUser(userId, hotProducts.getContent());
        data.put("guessLikeProducts", guessLikeProducts);

        return R.success(data);
    }

    // 基于用户收藏获取推荐商品
    private List<Product> getRecommendProductsForUser(Long userId, List<Product> fallbackProducts) {
        // 用户未登录或无有效用户ID：直接返回销量兜底
        if (userId == null) {
            return fallbackProducts;
        }

        // 查询用户收藏的商品
        List<Favorite> favorites = favoriteService.getAllFavoritesByUser(userId);
        if (favorites == null || favorites.isEmpty()) {
            return fallbackProducts;
        }

        // 提取收藏的商品ID
        List<Long> favoriteProductIds = favorites.stream()
                .map(Favorite::getProductId)
                .collect(Collectors.toList());

        // 查询收藏商品的分类
        List<Product> favoriteProducts = productService.getProductsByIds(favoriteProductIds);
        if (favoriteProducts == null || favoriteProducts.isEmpty()) {
            return fallbackProducts;
        }

        // 提取分类ID（去重）
        Set<Long> categoryIds = favoriteProducts.stream()
                .map(Product::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (categoryIds.isEmpty()) {
            return fallbackProducts;
        }

        // 按销量推荐同分类商品
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "salesCount"));
        Page<Product> recommendPage = productRepository.findByCategoryIdInAndStatus(
                new ArrayList<>(categoryIds), 1, pageable);
        // 确保返回的列表是可变的
        List<Product> recommendProducts = new ArrayList<>(recommendPage.getContent());

        // 推荐结果不足时，用销量商品补齐
        if (recommendProducts.size() < 20) {
            Set<Long> seenIds = recommendProducts.stream()
                    .map(Product::getId)
                    .collect(Collectors.toSet());
            for (Product p : fallbackProducts) {
                if (!seenIds.contains(p.getId())) {
                    recommendProducts.add(p);
                    seenIds.add(p.getId());
                    if (recommendProducts.size() >= 20) break;
                }
            }
        }

        return recommendProducts.subList(0, Math.min(20, recommendProducts.size()));
    }

    // 获取热门搜索
    @GetMapping("/hot-search")
    public R<List<String>> getHotSearch() {
        return R.success(HOT_SEARCH_KEYWORDS);
    }

    @PostMapping("/{id}/stock")
    public R<Void> updateStock(@PathVariable Long id, @RequestParam Integer quantity) {
        productService.updateStock(id, quantity);
        return R.success(null);
    }

    @PostMapping("/{id}/sales")
    public R<Void> updateSalesCount(@PathVariable Long id, @RequestParam Integer quantity) {
        productService.updateSalesCount(id, quantity);
        return R.success(null);
    }
}