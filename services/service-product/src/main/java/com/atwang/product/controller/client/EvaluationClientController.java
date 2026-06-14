package com.atwang.product.controller.client;

import com.atwang.product.bean.Evaluation;
import com.atwang.product.common.R;
import com.atwang.product.dto.EvaluationDTO;
import com.atwang.product.service.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/client/evaluations")
public class EvaluationClientController {

    @Autowired
    private EvaluationService evaluationService;

    @GetMapping("/product/{productId}")
    public R<Page<Evaluation>> getEvaluationsByProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Evaluation> evaluations = evaluationService.getEvaluationsByProduct(productId, pageNum, pageSize);
        return R.success(evaluations);
    }

    @GetMapping("/product/{productId}/count")
    public R<Map<String, Long>> getEvaluationCount(@PathVariable Long productId) {
        long count = evaluationService.countByProductId(productId);
        return R.success(Map.of("count", count));
    }

    @PostMapping
    public R<Evaluation> createEvaluation(@RequestBody EvaluationDTO dto) {
        if (dto.getProductId() == null || dto.getUserId() == null) {
            return R.error("商品ID和用户ID不能为空");
        }
        if (dto.getRating() == null || dto.getRating() < 1 || dto.getRating() > 5) {
            return R.error("评分必须在1-5之间");
        }
        Evaluation evaluation = evaluationService.createEvaluation(dto);
        return R.success("评价提交成功", evaluation);
    }

    @GetMapping("/user/{userId}")
    public R<Page<Evaluation>> getUserEvaluations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Evaluation> evaluations = evaluationService.getEvaluationsByUser(userId, pageNum, pageSize);
        return R.success(evaluations);
    }

    @DeleteMapping("/{id}")
    public R<Void> deleteEvaluation(
            @PathVariable Long id,
            @RequestParam Long userId) {
        try {
            evaluationService.deleteEvaluationByUser(id, userId);
            return R.success("评价已删除", null);
        } catch (RuntimeException e) {
            return R.error(e.getMessage());
        }
    }
}