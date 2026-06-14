package com.atwang.product.repository;

import com.atwang.product.bean.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByParentId(Long parentId);

    List<Category> findByParentIdOrderBySortOrderAsc(Long parentId);

    List<Category> findAllByOrderBySortOrderAsc();

    List<Category> findByNameContaining(String name);
}