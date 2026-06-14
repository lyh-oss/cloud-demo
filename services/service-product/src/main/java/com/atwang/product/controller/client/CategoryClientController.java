package com.atwang.product.controller.client;

import com.atwang.product.bean.Category;
import com.atwang.product.common.R;
import com.atwang.product.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/client/categories")
public class CategoryClientController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public R<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return R.success(categories);
    }

    @GetMapping("/parent/{parentId}")
    public R<List<Category>> getCategoriesByParentId(@PathVariable Long parentId) {
        List<Category> categories = categoryService.getCategoriesByParentId(parentId);
        return R.success(categories);
    }

    @GetMapping("/{id}")
    public R<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        if (category != null) {
            return R.success(category);
        }
        return R.error("分类不存在");
    }

    @GetMapping("/tree")
    public R<List<Category>> getCategoryTree() {
        List<Category> categories = categoryService.getCategoryTree();
        return R.success(categories);
    }
}