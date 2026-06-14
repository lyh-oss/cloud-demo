package com.atwang.admin.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SalesStatsDTO {
    private LocalDateTime date;
    private BigDecimal sales;
    private Long orderCount;
}
