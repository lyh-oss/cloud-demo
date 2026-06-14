package com.atwang.product.service.impl;

import com.atwang.product.bean.Category;
import com.atwang.product.dto.CategoryDTO;
import com.atwang.product.repository.CategoryRepository;
import com.atwang.product.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderBySortOrderAsc();
    }

    @Override
    public List<Category> getCategoriesByParentId(Long parentId) {
        return categoryRepository.findByParentIdOrderBySortOrderAsc(parentId);
    }

    @Override
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Category createCategory(CategoryDTO dto) {
        Category category = new Category();
        category.setParentId(dto.getParentId());
        category.setName(dto.getName());
        category.setIcon(dto.getIcon());
        category.setSortOrder(dto.getSortOrder());
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public Category updateCategory(Long id, CategoryDTO dto) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category != null) {
            if (dto.getParentId() != null) {
                category.setParentId(dto.getParentId());
            }
            if (dto.getName() != null) {
                category.setName(dto.getName());
            }
            if (dto.getIcon() != null) {
                category.setIcon(dto.getIcon());
            }
            if (dto.getSortOrder() != null) {
                category.setSortOrder(dto.getSortOrder());
            }
            return categoryRepository.save(category);
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Category updateCategoryStatus(Long id, Integer status) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category != null) {
            category.setStatus(status);
            return categoryRepository.save(category);
        }
        return null;
    }

    @Override
    public List<Category> getCategoryTree() {
        List<Category> allCategories = categoryRepository.findAllByOrderBySortOrderAsc();
        Map<Long, List<Category>> childrenMap = allCategories.stream()
                .filter(c -> c.getParentId() != null && c.getParentId() != 0)
                .collect(Collectors.groupingBy(Category::getParentId));

        List<Category> tree = new ArrayList<>();
        for (Category category : allCategories) {
            if (category.getParentId() == null || category.getParentId() == 0) {
                tree.add(category);
            }
        }
        return tree;
    }
}