package com.atwang.product.service;

import com.atwang.product.bean.Evaluation;
import com.atwang.product.dto.EvaluationDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface EvaluationService {

    Page<Evaluation> getEvaluationsByProduct(Long productId, Integer pageNum, Integer pageSize);

    Page<Evaluation> getAllEvaluations(Integer pageNum, Integer pageSize);

    Page<Evaluation> searchEvaluations(String keyword, Integer rating, Integer pageNum, Integer pageSize);

    Evaluation getEvaluationById(Long id);

    Evaluation createEvaluation(EvaluationDTO dto);

    Evaluation updateEvaluation(Long id, EvaluationDTO dto);

    void deleteEvaluation(Long id);

    void batchDeleteEvaluations(List<Long> ids);

    void hideEvaluation(Long id);

    long countByProductId(Long productId);

    Page<Evaluation> getEvaluationsByUser(Long userId, Integer pageNum, Integer pageSize);

    void deleteEvaluationByUser(Long id, Long userId);
}
