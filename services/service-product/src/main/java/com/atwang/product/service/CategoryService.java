package com.atwang.product.service;

import com.atwang.product.bean.Category;
import com.atwang.product.dto.CategoryDTO;

import java.util.List;

public interface CategoryService {

    List<Category> getAllCategories();

    List<Category> getCategoriesByParentId(Long parentId);

    Category getCategoryById(Long id);

    Category createCategory(CategoryDTO dto);

    Category updateCategory(Long id, CategoryDTO dto);

    void deleteCategory(Long id);

    Category updateCategoryStatus(Long id, Integer status);

    List<Category> getCategoryTree();
}