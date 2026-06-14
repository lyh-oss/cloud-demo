package com.atwang.product.controller;

import com.atwang.product.common.R;
import com.atwang.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics/products")
public class StatisticsController {

    @Autowired
    private ProductService productService;

    @GetMapping("/count")
    public R<Long> getProductCount() {
        return R.success(productService.countProducts());
    }

    @GetMapping("/low-stock-count")
    public R<Long> getLowStockCount() {
        return R.success(productService.countLowStockProducts());
    }

    @GetMapping("/top-selling")
    public R<List<Map<String, Object>>> getTopSellingProducts(@RequestParam(defaultValue = "10") Integer limit) {
        return R.success(productService.getTopSellingProducts(limit));
    }

    @GetMapping("/category-sales")
    public R<List<Map<String, Object>>> getCategorySales() {
        return R.success(productService.getCategorySales());
    }
}
