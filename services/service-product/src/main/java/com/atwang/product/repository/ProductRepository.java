package com.atwang.product.repository;

import com.atwang.product.bean.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    Page<Product> findByNameContaining(String keyword, Pageable pageable);

    Page<Product> findByCategoryIdAndNameContaining(Long categoryId, String keyword, Pageable pageable);

    Page<Product> findByStatus(Integer status, Pageable pageable);

    Page<Product> findByCategoryIdAndStatus(Long categoryId, Integer status, Pageable pageable);

    Page<Product> findByNameContainingAndStatus(String keyword, Integer status, Pageable pageable);

    Page<Product> findByCategoryIdAndNameContainingAndStatus(Long categoryId, String keyword, Integer status, Pageable pageable);

    Page<Product> findByCategoryIdInAndStatus(List<Long> categoryIds, Integer status, Pageable pageable);

    List<Product> findByIdIn(List<Long> ids);

    List<Product> findByStatus(Integer status);

    Long countByStockLessThan(Integer stock);

    @Query("SELECT p FROM Product p WHERE p.status = 1 ORDER BY p.salesCount DESC")
    List<Product> findTopSellingProducts(Pageable pageable);
}
