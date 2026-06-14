package com.atwang.product.dto;

import lombok.Data;

@Data
public class CategoryDTO {

    private Long id;
    private Long parentId;
    private String name;
    private String icon;
    private Integer sortOrder;
}