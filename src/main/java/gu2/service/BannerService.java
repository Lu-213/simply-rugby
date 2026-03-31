package gu2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import gu2.entity.Banner;

import java.util.List;

public interface BannerService extends IService<Banner> {
    Integer addBanner(Banner banner);

    Integer updateBanner(Banner banner);

    // ✅ 修复参数类型为 String
    Integer deleteBanner(String id);

    // ✅ 修复参数类型为 String
    Banner getBannerById(String id);

    List<Banner> getBanner(String keyWords);

    List<Banner> specGetList(String keyWords);
}