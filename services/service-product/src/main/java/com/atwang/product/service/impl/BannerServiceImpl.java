package com.atwang.product.service.impl;

import com.atwang.product.bean.Banner;
import com.atwang.product.repository.BannerRepository;
import com.atwang.product.service.BannerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BannerServiceImpl implements BannerService {

    private final BannerRepository bannerRepository;

    public BannerServiceImpl(BannerRepository bannerRepository) {
        this.bannerRepository = bannerRepository;
    }

    @Override
    public List<Banner> getAllBanners() {
        return bannerRepository.findByStatusOrderBySortOrderAsc(1);
    }

    @Override
    public Banner getBannerById(Long id) {
        return bannerRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Banner createBanner(Banner banner) {
        return bannerRepository.save(banner);
    }

    @Override
    @Transactional
    public Banner updateBanner(Long id, Banner banner) {
        Banner existingBanner = bannerRepository.findById(id).orElse(null);
        if (existingBanner != null) {
            if (banner.getImage() != null) {
                existingBanner.setImage(banner.getImage());
            }
            if (banner.getLink() != null) {
                existingBanner.setLink(banner.getLink());
            }
            if (banner.getTitle() != null) {
                existingBanner.setTitle(banner.getTitle());
            }
            if (banner.getSortOrder() != null) {
                existingBanner.setSortOrder(banner.getSortOrder());
            }
            if (banner.getStatus() != null) {
                existingBanner.setStatus(banner.getStatus());
            }
            return bannerRepository.save(existingBanner);
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteBanner(Long id) {
        bannerRepository.deleteById(id);
    }
}