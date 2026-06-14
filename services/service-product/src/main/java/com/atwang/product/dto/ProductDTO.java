package com.atwang.product.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDTO {

    private Long id;
    private Long categoryId;
    private String name;
    private String description;
    private String mainImage;
    private List<String> images;
    private BigDecimal price;
    private Integer stock;
    private Integer isNew;
    private Integer isPromotion;
    private Integer status;
}