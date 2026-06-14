package com.atwang.cart.repository;

import com.atwang.product.bean.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUserId(Long userId);

    Optional<CartItem> findByUserIdAndProductIdAndSkuId(Long userId, Long productId, Long skuId);

    @Modifying
    @Query("UPDATE CartItem c SET c.quantity = :quantity, c.updatedAt = CURRENT_TIMESTAMP WHERE c.id = :id")
    int updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);

    @Modifying
    @Query("UPDATE CartItem c SET c.selected = :selected, c.updatedAt = CURRENT_TIMESTAMP WHERE c.id = :id")
    int updateSelected(@Param("id") Long id, @Param("selected") Integer selected);

    @Modifying
    @Query("UPDATE CartItem c SET c.selected = :selected, c.updatedAt = CURRENT_TIMESTAMP WHERE c.userId = :userId")
    int updateAllSelected(@Param("userId") Long userId, @Param("selected") Integer selected);

    @Modifying
    @Query("DELETE FROM CartItem c WHERE c.userId = :userId AND c.id IN :ids")
    int deleteByIds(@Param("userId") Long userId, @Param("ids") List<Long> ids);

    @Modifying
    @Query("DELETE FROM CartItem c WHERE c.userId = :userId AND c.selected = 1")
    int deleteSelectedItems(@Param("userId") Long userId);

    @Query("SELECT COUNT(c) FROM CartItem c WHERE c.userId = :userId")
    int countByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(c) FROM CartItem c WHERE c.userId = :userId AND c.selected = 1")
    int countSelectedByUserId(@Param("userId") Long userId);

    void deleteByUserId(Long userId);
}
