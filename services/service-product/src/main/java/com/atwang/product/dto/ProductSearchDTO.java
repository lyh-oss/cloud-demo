package com.atwang.product.dto;

import lombok.Data;

@Data
public class ProductSearchDTO {

    private String keyword;
    private Long categoryId;
    private String sortBy;
    private String sortOrder;
    private Integer pageNum;
    private Integer pageSize;

    public ProductSearchDTO() {
        this.pageNum = 1;
        this.pageSize = 10;
        this.sortBy = "created_at";
        this.sortOrder = "desc";
    }
}