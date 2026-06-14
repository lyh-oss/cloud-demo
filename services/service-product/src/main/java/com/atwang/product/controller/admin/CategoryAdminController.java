package com.atwang.product.controller.admin;

import com.atwang.product.annotation.PermissionConstants;
import com.atwang.product.annotation.RequiresPermission;
import com.atwang.product.bean.Category;
import com.atwang.product.common.R;
import com.atwang.product.dto.CategoryDTO;
import com.atwang.product.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.CATEGORY_MANAGER}, logical = "OR")
public class CategoryAdminController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.CATEGORY_MANAGER}, logical = "OR")
    public R<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return R.success(categories);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.CATEGORY_MANAGER}, logical = "OR")
    public R<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        if (category != null) {
            return R.success(category);
        }
        return R.error("分类不存在");
    }

    @PostMapping
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.CATEGORY_MANAGER}, logical = "OR")
    public R<Category> createCategory(@RequestBody CategoryDTO dto) {
        if (dto.getName() == null || dto.getName().isEmpty()) {
            return R.error("分类名称不能为空");
        }
        Category category = categoryService.createCategory(dto);
        return R.success("分类创建成功", category);
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.CATEGORY_MANAGER}, logical = "OR")
    public R<Category> updateCategory(@PathVariable Long id, @RequestBody CategoryDTO dto) {
        Category category = categoryService.updateCategory(id, dto);
        if (category != null) {
            return R.success("分类更新成功", category);
        }
        return R.error("分类不存在");
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.CATEGORY_MANAGER}, logical = "OR")
    public R<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return R.success("分类删除成功", null);
    }

    @PutMapping("/{id}/status")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.CATEGORY_MANAGER}, logical = "OR")
    public R<Category> updateCategoryStatus(@PathVariable Long id, @RequestParam Integer status) {
        Category category = categoryService.updateCategoryStatus(id, status);
        if (category != null) {
            return R.success(status == 1 ? "分类已启用" : "分类已禁用", category);
        }
        return R.error("分类不存在");
    }
}
