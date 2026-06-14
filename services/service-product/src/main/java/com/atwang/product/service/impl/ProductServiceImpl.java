package com.atwang.product.service.impl;

import com.alibaba.fastjson.JSON;
import com.atwang.product.bean.Category;
import com.atwang.product.bean.Product;
import com.atwang.product.dto.ProductDTO;
import com.atwang.product.dto.ProductSearchDTO;
import com.atwang.product.repository.CategoryRepository;
import com.atwang.product.repository.ProductRepository;
import com.atwang.product.service.ProductCacheService;
import com.atwang.product.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductCacheService productCacheService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public Product getProductById(Long id) {
        // 1. 先查缓存
        Product cachedProduct = productCacheService.getProductById(id);
        if (cachedProduct != null) {
            return cachedProduct;
        }

        // 2. 缓存未命中，查数据库
        Product product = productRepository.findById(id).orElse(null);

        // 3. 写入缓存
        if (product != null) {
            productCacheService.cacheProduct(product);
        }

        return product;
    }

    @Override
    public Page<Product> searchProducts(ProductSearchDTO searchDTO) {
        Sort sort = Sort.by(
                "desc".equalsIgnoreCase(searchDTO.getSortOrder()) 
                    ? Sort.Direction.DESC 
                    : Sort.Direction.ASC,
                getSortField(searchDTO.getSortBy())
        );
        Pageable pageable = PageRequest.of(
                searchDTO.getPageNum() - 1, 
                searchDTO.getPageSize(), 
                sort
        );

        String keyword = searchDTO.getKeyword();
        Long categoryId = searchDTO.getCategoryId();

        if (categoryId != null && keyword != null && !keyword.isEmpty()) {
            return productRepository.findByCategoryIdAndNameContainingAndStatus(categoryId, keyword, 1, pageable);
        } else if (categoryId != null) {
            return productRepository.findByCategoryIdAndStatus(categoryId, 1, pageable);
        } else if (keyword != null && !keyword.isEmpty()) {
            Page<Product> products = productRepository.findByNameContainingAndStatus(keyword, 1, pageable);
            
            if (products.getTotalElements() == 0) {
                logger.info("商品名称搜索无结果，尝试按分类搜索: {}", keyword);
                List<Category> categories = categoryRepository.findByNameContaining(keyword);
                
                if (!categories.isEmpty()) {
                    Set<Long> categoryIds = new HashSet<>();
                    for (Category category : categories) {
                        categoryIds.add(category.getId());
                        List<Category> children = categoryRepository.findByParentId(category.getId());
                        for (Category child : children) {
                            categoryIds.add(child.getId());
                        }
                    }
                    
                    return productRepository.findByCategoryIdInAndStatus(new ArrayList<>(categoryIds), 1, pageable);
                }
            }
            
            return products;
        } else {
            return productRepository.findByStatus(1, pageable);
        }
    }

    @Override
    public Page<Product> getProductsByCategory(Long categoryId, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return productRepository.findByCategoryIdAndStatus(categoryId, 1, pageable);
    }

    @Override
    @Transactional
    public Product createProduct(ProductDTO dto) {
        Product product = new Product();
        product.setCategoryId(dto.getCategoryId());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setMainImage(dto.getMainImage());
        if (dto.getImages() != null) {
            product.setImages(JSON.toJSONString(dto.getImages()));
        }
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setIsNew(dto.getIsNew() != null ? dto.getIsNew() : 0);
        product.setIsPromotion(dto.getIsPromotion() != null ? dto.getIsPromotion() : 0);
        product.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        Product savedProduct = productRepository.save(product);

        // 清除相关缓存
        productCacheService.clearAllProductCache();
        if (dto.getCategoryId() != null) {
            productCacheService.deleteCategoryProductsCache(dto.getCategoryId());
        }

        return savedProduct;
    }

    @Override
    @Transactional
    public Product updateProduct(Long id, ProductDTO dto) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            if (dto.getCategoryId() != null) {
                product.setCategoryId(dto.getCategoryId());
            }
            if (dto.getName() != null) {
                product.setName(dto.getName());
            }
            if (dto.getDescription() != null) {
                product.setDescription(dto.getDescription());
            }
            if (dto.getMainImage() != null) {
                product.setMainImage(dto.getMainImage());
            }
            if (dto.getImages() != null) {
                product.setImages(JSON.toJSONString(dto.getImages()));
            }
            if (dto.getPrice() != null) {
                product.setPrice(dto.getPrice());
            }
            if (dto.getStock() != null) {
                product.setStock(dto.getStock());
            }
            if (dto.getIsNew() != null) {
                product.setIsNew(dto.getIsNew());
            }
            if (dto.getIsPromotion() != null) {
                product.setIsPromotion(dto.getIsPromotion());
            }
            if (dto.getStatus() != null) {
                product.setStatus(dto.getStatus());
            }
            Product updatedProduct = productRepository.save(product);

            // 清除相关缓存
            productCacheService.deleteProductCache(id);
            productCacheService.clearAllProductCache();
            if (dto.getCategoryId() != null) {
                productCacheService.deleteCategoryProductsCache(dto.getCategoryId());
            }

            return updatedProduct;
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id).orElse(null);
        Long categoryId = null;
        if (product != null) {
            categoryId = product.getCategoryId();
        }
        productRepository.deleteById(id);

        // 清除相关缓存
        productCacheService.deleteProductCache(id);
        productCacheService.clearAllProductCache();
        if (categoryId != null) {
            productCacheService.deleteCategoryProductsCache(categoryId);
        }
    }

    @Override
    @Transactional
    public void updateStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            product.setStock(product.getStock() + quantity);
            productRepository.save(product);

            // 清除相关缓存
            productCacheService.deleteProductCache(productId);
        }
    }

    @Override
    @Transactional
    public void updateSalesCount(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            product.setSalesCount(product.getSalesCount() + quantity);
            productRepository.save(product);

            // 清除相关缓存
            productCacheService.deleteProductCache(productId);
        }
    }

    @Override
    public List<Product> getProductsByIds(List<Long> ids) {
        return productRepository.findByIdIn(ids);
    }

    @Override
    public long countProducts() {
        return productRepository.count();
    }

    @Override
    public long countLowStockProducts() {
        return productRepository.countByStockLessThan(10);
    }

    @Override
    public List<Map<String, Object>> getTopSellingProducts(int limit) {
        List<Map<String, Object>> result = new ArrayList<>();
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "salesCount"));
        Page<Product> products = productRepository.findByStatus(1, pageable);
        
        for (Product product : products.getContent()) {
            Map<String, Object> item = new HashMap<>();
            item.put("productId", product.getId());
            item.put("productName", product.getName());
            item.put("salesCount", product.getSalesCount());
            item.put("totalAmount", product.getPrice().multiply(BigDecimal.valueOf(product.getSalesCount())));
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getCategorySales() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<Product> products = productRepository.findByStatus(1);
        
        Map<Long, Map<String, Object>> categoryMap = new HashMap<>();
        for (Product product : products) {
            Long categoryId = product.getCategoryId();
            if (!categoryMap.containsKey(categoryId)) {
                Map<String, Object> cat = new HashMap<>();
                cat.put("categoryId", categoryId);
                cat.put("categoryName", "分类" + categoryId);
                cat.put("salesCount", 0L);
                cat.put("totalAmount", BigDecimal.ZERO);
                categoryMap.put(categoryId, cat);
            }
            Map<String, Object> cat = categoryMap.get(categoryId);
            cat.put("salesCount", (Long) cat.get("salesCount") + (product.getSalesCount() != null ? product.getSalesCount() : 0));
            cat.put("totalAmount", ((BigDecimal) cat.get("totalAmount")).add(
                    product.getPrice().multiply(BigDecimal.valueOf(product.getSalesCount() != null ? product.getSalesCount() : 0))
            ));
        }
        
        result.addAll(categoryMap.values());
        result.sort((a, b) -> Long.compare((Long) b.get("salesCount"), (Long) a.get("salesCount")));
        return result;
    }

    private String getSortField(String sortBy) {
        if ("price".equalsIgnoreCase(sortBy)) {
            return "price";
        } else if ("salesCount".equalsIgnoreCase(sortBy) || "sales".equalsIgnoreCase(sortBy)) {
            return "salesCount";
        } else if ("createdAt".equalsIgnoreCase(sortBy) || "new".equalsIgnoreCase(sortBy)) {
            return "createdAt";
        }
        return "createdAt";
    }
}
