package com.atwang.product.controller.client;

import com.atwang.product.bean.Banner;
import com.atwang.product.service.BannerService;
import com.atwang.product.common.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/client/banners")
public class BannerClientController {

    private final BannerService bannerService;

    public BannerClientController(BannerService bannerService) {
        this.bannerService = bannerService;
    }

    @GetMapping
    public R<List<Banner>> getBanners() {
        List<Banner> banners = bannerService.getAllBanners();
        return R.success(banners);
    }
}