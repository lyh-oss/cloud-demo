package com.atwang.product.controller.admin;

import com.atwang.product.bean.Banner;
import com.atwang.product.service.BannerService;
import com.atwang.product.common.R;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/banners")
public class BannerAdminController {

    private final BannerService bannerService;

    public BannerAdminController(BannerService bannerService) {
        this.bannerService = bannerService;
    }

    @GetMapping
    public R<List<Banner>> getAllBanners() {
        List<Banner> banners = bannerService.getAllBanners();
        return R.success(banners);
    }

    @GetMapping("/{id}")
    public R<Banner> getBannerById(@PathVariable Long id) {
        Banner banner = bannerService.getBannerById(id);
        if (banner != null) {
            return R.success(banner);
        }
        return R.error("轮播图不存在");
    }

    @PostMapping
    public R<Banner> createBanner(@RequestBody Banner banner) {
        Banner createdBanner = bannerService.createBanner(banner);
        return R.success("创建成功", createdBanner);
    }

    @PutMapping("/{id}")
    public R<Banner> updateBanner(@PathVariable Long id, @RequestBody Banner banner) {
        Banner updatedBanner = bannerService.updateBanner(id, banner);
        if (updatedBanner != null) {
            return R.success("更新成功", updatedBanner);
        }
        return R.error("轮播图不存在");
    }

    @DeleteMapping("/{id}")
    public R<String> deleteBanner(@PathVariable Long id) {
        bannerService.deleteBanner(id);
        return R.success("删除成功", null);
    }
}