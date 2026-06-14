package com.atwang.product.service;

import com.atwang.product.bean.Product;
import com.atwang.product.dto.ProductDTO;
import com.atwang.product.dto.ProductSearchDTO;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface ProductService {

    Product getProductById(Long id);

    Page<Product> searchProducts(ProductSearchDTO searchDTO);

    Page<Product> getProductsByCategory(Long categoryId, Integer pageNum, Integer pageSize);

    Product createProduct(ProductDTO dto);

    Product updateProduct(Long id, ProductDTO dto);

    void deleteProduct(Long id);

    void updateStock(Long productId, Integer quantity);

    void updateSalesCount(Long productId, Integer quantity);

    List<Product> getProductsByIds(List<Long> ids);

    long countProducts();

    long countLowStockProducts();

    List<Map<String, Object>> getTopSellingProducts(int limit);

    List<Map<String, Object>> getCategorySales();
}
