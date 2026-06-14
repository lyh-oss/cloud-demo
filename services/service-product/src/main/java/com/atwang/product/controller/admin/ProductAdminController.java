package com.atwang.product.controller.admin;

import com.atwang.product.annotation.PermissionConstants;
import com.atwang.product.annotation.RequiresPermission;
import com.atwang.product.bean.Product;
import com.atwang.product.common.R;
import com.atwang.product.dto.ProductDTO;
import com.atwang.product.dto.ProductSearchDTO;
import com.atwang.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/products")
@RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.PRODUCT_MANAGER}, logical = "OR")
public class ProductAdminController {

    @Autowired
    private ProductService productService;

    @GetMapping("/{id}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.PRODUCT_VIEW}, logical = "OR")
    public R<Product> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product != null) {
            return R.success(product);
        }
        return R.error("商品不存在");
    }

    @GetMapping
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.PRODUCT_VIEW}, logical = "OR")
    public R<Page<Product>> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        ProductSearchDTO searchDTO = new ProductSearchDTO();
        searchDTO.setKeyword(keyword);
        searchDTO.setCategoryId(categoryId);
        searchDTO.setSortBy(sortBy);
        searchDTO.setSortOrder(sortOrder);
        searchDTO.setPageNum(pageNum);
        searchDTO.setPageSize(pageSize);
        
        Page<Product> products = productService.searchProducts(searchDTO);
        return R.success(products);
    }

    @PostMapping
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.PRODUCT_EDIT}, logical = "OR")
    public R<Product> createProduct(@RequestBody ProductDTO dto) {
        if (dto.getName() == null || dto.getName().isEmpty()) {
            return R.error("商品名称不能为空");
        }
        if (dto.getPrice() == null) {
            return R.error("商品价格不能为空");
        }
        if (dto.getStock() == null) {
            return R.error("商品库存不能为空");
        }
        Product product = productService.createProduct(dto);
        return R.success("商品创建成功", product);
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.PRODUCT_EDIT}, logical = "OR")
    public R<Product> updateProduct(@PathVariable Long id, @RequestBody ProductDTO dto) {
        Product product = productService.updateProduct(id, dto);
        if (product != null) {
            return R.success("商品更新成功", product);
        }
        return R.error("商品不存在");
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.PRODUCT_DELETE}, logical = "OR")
    public R<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return R.success("商品删除成功", null);
    }

    @PutMapping("/{id}/status")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.PRODUCT_EDIT}, logical = "OR")
    public R<Void> updateProductStatus(@PathVariable Long id, @RequestParam Integer status) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return R.error("商品不存在");
        }
        ProductDTO dto = new ProductDTO();
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        dto.setDescription(product.getDescription());
        dto.setMainImage(product.getMainImage());
        dto.setCategoryId(product.getCategoryId());
        dto.setStatus(status);
        productService.updateProduct(id, dto);
        return R.success(status == 1 ? "商品已上架" : "商品已下架", null);
    }

    @PostMapping("/batch/delete")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.PRODUCT_DELETE}, logical = "OR")
    public R<Void> batchDeleteProducts(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            productService.deleteProduct(id);
        }
        return R.success("批量删除成功", null);
    }

    @PostMapping("/batch/update-status")
    @RequiresPermission(value = {PermissionConstants.SUPER_ADMIN, PermissionConstants.PRODUCT_EDIT}, logical = "OR")
    public R<Void> batchUpdateStatus(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) request.get("ids");
        Integer status = (Integer) request.get("status");
        for (Long id : ids) {
            Product product = productService.getProductById(id);
            if (product != null) {
                ProductDTO dto = new ProductDTO();
                dto.setName(product.getName());
                dto.setPrice(product.getPrice());
                dto.setStock(product.getStock());
                dto.setDescription(product.getDescription());
                dto.setMainImage(product.getMainImage());
                dto.setCategoryId(product.getCategoryId());
                dto.setStatus(status);
                productService.updateProduct(id, dto);
            }
        }
        return R.success("批量更新状态成功", null);
    }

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
