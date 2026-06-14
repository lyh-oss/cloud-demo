package com.atwang.cart.feign;

import com.atwang.cart.common.R;
import com.atwang.product.bean.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "service-product")
public interface ProductFeignClient {

    @GetMapping("/api/client/products/{id}")
    R<Product> getProductById(@PathVariable("id") Long id);

    @GetMapping("/api/client/products/batch")
    R<List<Product>> getProductsByIds(@RequestParam("ids") List<Long> ids);
}
