package com.atwang.product.service;

import com.atwang.product.bean.Banner;

import java.util.List;

public interface BannerService {
    List<Banner> getAllBanners();
    Banner getBannerById(Long id);
    Banner createBanner(Banner banner);
    Banner updateBanner(Long id, Banner banner);
    void deleteBanner(Long id);
}