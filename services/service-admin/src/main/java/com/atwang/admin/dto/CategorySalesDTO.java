package com.atwang.admin.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CategorySalesDTO {
    private Long categoryId;
    private String categoryName;
    private Long salesCount;
    private BigDecimal totalAmount;
}
