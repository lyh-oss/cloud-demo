package com.atwang.admin.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductStatsDTO {
    private Long productId;
    private String productName;
    private Long salesCount;
    private BigDecimal totalAmount;
}
