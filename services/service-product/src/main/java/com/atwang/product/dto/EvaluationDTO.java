package com.atwang.product.dto;

import lombok.Data;

import java.util.List;

@Data
public class EvaluationDTO {

    private Long productId;
    private Long userId;
    private Long orderId;
    private Integer rating;
    private String content;
    private List<String> images;
}