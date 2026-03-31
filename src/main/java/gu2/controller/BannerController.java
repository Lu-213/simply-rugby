package gu2.controller;

import gu2.common.Result;
import gu2.entity.Banner;
import gu2.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequestMapping("/banner")
public class BannerController {
    @Autowired
    private BannerService bannerService;

    @PostMapping("/add")
    @ResponseBody
    public Result<Void> add(Banner banner) {
        Integer status = bannerService.addBanner(banner);
        return status == 0 ? Result.success() : Result.failed("新增轮播图失败");
    }

    // ✅ 修复删除方法参数类型为 String
    @PostMapping("/delete")
    @ResponseBody
    public Result<Void> delete(String id) {
        // ✅ 增加参数校验，避免空指针
        if (id == null || id.isEmpty()) {
            return Result.failed("轮播图ID不能为空");
        }
        Integer status = bannerService.deleteBanner(id);
        return status == 0 ? Result.success() : Result.failed("删除轮播图失败");
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<Void> update(Banner banner) {
        // ✅ 增加参数校验
        if (banner.getId() == null || banner.getId().isEmpty()) {
            return Result.failed("轮播图ID不能为空");
        }
        Integer status = bannerService.updateBanner(banner);
        return status == 0 ? Result.success() : Result.failed("修改轮播图失败");
    }

    // ✅ 修复查询详情参数类型为 String
    @GetMapping("/getDetail")
    @ResponseBody
    public Result<Banner> getDetail(String id) {
        if (id == null || id.isEmpty()) {
            return Result.failed("轮播图ID不能为空");
        }
        Banner banner = bannerService.getBannerById(id);
        return Result.success(banner);
    }

    // ✅ 增加容错，keyWords 可为空
    @GetMapping("/getList")
    @ResponseBody
    public Result<List<Banner>> getList(String keyWords) {
        // ✅ 处理 keyWords 为 null 的情况
        List<Banner> list = bannerService.getBanner(keyWords == null ? "" : keyWords);
        return Result.success(list);
    }

    // ✅ 增加容错，避免 specGetList 报500
    @GetMapping("/getSpecList")
    @ResponseBody
    public Result<List<Banner>> specGetList(String keyWords) {
        List<Banner> list = bannerService.specGetList(keyWords == null ? "" : keyWords);
        return Result.success(list);
    }
}