package com.atwang.order.repository;

import com.atwang.order.bean.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RefundRepository extends JpaRepository<Refund, Long> {

    Optional<Refund> findByOrderId(Long orderId);

    List<Refund> findByStatus(String status);

    List<Refund> findByUserId(Long userId);

    @Modifying
    @Query("UPDATE Refund r SET r.status = :status, r.processedAt = CURRENT_TIMESTAMP WHERE r.id = :refundId")
    void updateStatus(@Param("refundId") Long refundId, @Param("status") String status);
}