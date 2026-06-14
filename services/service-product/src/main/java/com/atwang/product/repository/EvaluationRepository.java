package com.atwang.product.repository;

import com.atwang.product.bean.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    Page<Evaluation> findByProductIdAndIsShow(Long productId, Integer isShow, Pageable pageable);

    Page<Evaluation> findByProductId(Long productId, Pageable pageable);

    List<Evaluation> findByProductIdAndUserId(Long productId, Long userId);

    Page<Evaluation> findByUserId(Long userId, Pageable pageable);

    long countByProductIdAndIsShow(Long productId, Integer isShow);

    Page<Evaluation> findByContentContaining(String keyword, Pageable pageable);

    Page<Evaluation> findByRating(Integer rating, Pageable pageable);

    Page<Evaluation> findByContentContainingAndRating(String keyword, Integer rating, Pageable pageable);
}