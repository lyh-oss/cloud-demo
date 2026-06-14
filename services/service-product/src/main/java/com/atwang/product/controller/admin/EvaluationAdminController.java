package com.atwang.product.controller.admin;

import com.atwang.product.annotation.PermissionConstants;
import com.atwang.product.annotation.RequiresPermission;
import com.atwang.product.bean.Evaluation;
import com.atwang.product.common.R;
import com.atwang.product.dto.EvaluationDTO;
import com.atwang.product.service.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/evaluations")
@RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.EVALUATION_MANAGER}, logical = "OR")
public class EvaluationAdminController {

    @Autowired
    private EvaluationService evaluationService;

    @GetMapping("/product/{productId}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.EVALUATION_MANAGER}, logical = "OR")
    public R<Page<Evaluation>> getEvaluationsByProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Evaluation> evaluations = evaluationService.getEvaluationsByProduct(productId, pageNum, pageSize);
        return R.success(evaluations);
    }

    @GetMapping
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.EVALUATION_MANAGER}, logical = "OR")
    public R<Page<Evaluation>> getAllEvaluations(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer rating,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Evaluation> evaluations = evaluationService.searchEvaluations(keyword, rating, pageNum, pageSize);
        return R.success(evaluations);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.EVALUATION_MANAGER}, logical = "OR")
    public R<Evaluation> getEvaluationById(@PathVariable Long id) {
        Evaluation evaluation = evaluationService.getEvaluationById(id);
        if (evaluation != null) {
            return R.success(evaluation);
        }
        return R.error("评价不存在");
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.EVALUATION_MANAGER}, logical = "OR")
    public R<Evaluation> updateEvaluation(@PathVariable Long id, @RequestBody EvaluationDTO dto) {
        Evaluation evaluation = evaluationService.updateEvaluation(id, dto);
        if (evaluation != null) {
            return R.success("评价更新成功", evaluation);
        }
        return R.error("评价不存在");
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.EVALUATION_MANAGER}, logical = "OR")
    public R<Void> deleteEvaluation(@PathVariable Long id) {
        evaluationService.deleteEvaluation(id);
        return R.success("评价删除成功", null);
    }

    @PostMapping("/batch/delete")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.EVALUATION_MANAGER}, logical = "OR")
    public R<Void> batchDeleteEvaluations(@RequestBody List<Long> ids) {
        evaluationService.batchDeleteEvaluations(ids);
        return R.success("批量删除成功", null);
    }

    @PutMapping("/{id}/hide")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.EVALUATION_MANAGER}, logical = "OR")
    public R<Void> hideEvaluation(@PathVariable Long id) {
        evaluationService.hideEvaluation(id);
        return R.success("评价已隐藏", null);
    }
}
