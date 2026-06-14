package com.atwang.product.service.impl;

import com.alibaba.fastjson.JSON;
import com.atwang.product.bean.Evaluation;
import com.atwang.product.dto.EvaluationDTO;
import com.atwang.product.repository.EvaluationRepository;
import com.atwang.product.service.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EvaluationServiceImpl implements EvaluationService {

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Override
    public Page<Evaluation> getEvaluationsByProduct(Long productId, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return evaluationRepository.findByProductIdAndIsShow(productId, 1, pageable);
    }

    @Override
    public Page<Evaluation> getAllEvaluations(Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return evaluationRepository.findAll(pageable);
    }

    @Override
    public Page<Evaluation> searchEvaluations(String keyword, Integer rating, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        if (keyword != null && !keyword.isEmpty() && rating != null) {
            return evaluationRepository.findByContentContainingAndRating(keyword, rating, pageable);
        } else if (keyword != null && !keyword.isEmpty()) {
            return evaluationRepository.findByContentContaining(keyword, pageable);
        } else if (rating != null) {
            return evaluationRepository.findByRating(rating, pageable);
        } else {
            return evaluationRepository.findAll(pageable);
        }
    }

    @Override
    public Evaluation getEvaluationById(Long id) {
        return evaluationRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Evaluation createEvaluation(EvaluationDTO dto) {
        Evaluation evaluation = new Evaluation();
        evaluation.setProductId(dto.getProductId());
        evaluation.setUserId(dto.getUserId());
        evaluation.setOrderId(dto.getOrderId());
        evaluation.setRating(dto.getRating());
        evaluation.setContent(dto.getContent());
        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            evaluation.setImages(JSON.toJSONString(dto.getImages()));
        }
        return evaluationRepository.save(evaluation);
    }

    @Override
    @Transactional
    public Evaluation updateEvaluation(Long id, EvaluationDTO dto) {
        Evaluation evaluation = evaluationRepository.findById(id).orElse(null);
        if (evaluation != null) {
            if (dto.getRating() != null) {
                evaluation.setRating(dto.getRating());
            }
            if (dto.getContent() != null) {
                evaluation.setContent(dto.getContent());
            }
            if (dto.getImages() != null) {
                evaluation.setImages(JSON.toJSONString(dto.getImages()));
            }
            return evaluationRepository.save(evaluation);
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteEvaluation(Long id) {
        evaluationRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void batchDeleteEvaluations(List<Long> ids) {
        evaluationRepository.deleteAllById(ids);
    }

    @Override
    @Transactional
    public void hideEvaluation(Long id) {
        Evaluation evaluation = evaluationRepository.findById(id).orElse(null);
        if (evaluation != null) {
            evaluation.setIsShow(0);
            evaluationRepository.save(evaluation);
        }
    }

    @Override
    public long countByProductId(Long productId) {
        return evaluationRepository.countByProductIdAndIsShow(productId, 1);
    }

    @Override
    public Page<Evaluation> getEvaluationsByUser(Long userId, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return evaluationRepository.findByUserId(userId, pageable);
    }

    @Override
    @Transactional
    public void deleteEvaluationByUser(Long id, Long userId) {
        Evaluation evaluation = evaluationRepository.findById(id).orElse(null);
        if (evaluation != null && evaluation.getUserId().equals(userId)) {
            evaluationRepository.deleteById(id);
        } else {
            throw new RuntimeException("无权删除该评价或评价不存在");
        }
    }
}
