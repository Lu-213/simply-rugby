package gu2.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import gu2.entity.Banner;
import gu2.mapper.BannerMapper;
import gu2.service.BannerService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BannerServiceImpl extends ServiceImpl<BannerMapper, Banner> implements BannerService {
    @Resource
    private BannerMapper bannerMapper;

    // 新增轮播图（补充默认值，避免空指针）
    @Override
    public Integer addBanner(Banner banner) {
        // 排序默认0，状态默认1（启用）
        if (banner.getSort() == null) {
            banner.setSort(0);
        }
        // 如果你实体类加了status字段，补充这行；没加则删除
        // if (banner.getStatus() == null) {
        //     banner.setStatus(1);
        // }
        return this.save(banner) ? 0 : 1;
    }

    // 修改轮播图
    @Override
    public Integer updateBanner(Banner banner) {
        return this.updateById(banner) ? 0 : 1;
    }

    // 删除轮播图（修正参数类型为String，匹配实体类id）
    @Override
    public Integer deleteBanner(String id) {
        return this.removeById(id) ? 0 : 1;
    }

    // 查询单条轮播图（修正参数类型为String）
    @Override
    public Banner getBannerById(String id) {
        return this.getById(id);
    }

    // MP基础查询（修正字段名，匹配实体类name/title）
    @Override
    public List<Banner> getBanner(String keyWords) {
        QueryWrapper<Banner> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("sort");
        // 如果你实体类加了status字段，补充这行；没加则删除
        // queryWrapper.eq("status", 1);
        if (keyWords != null && !keyWords.isEmpty()) {
            // 匹配实体类的name字段（XML中已映射为title）
            queryWrapper.like("name", keyWords);
        }
        return this.list(queryWrapper);
    }

    // 自定义XML查询（完整实现，适配你的Mapper）
    @Override
    public List<Banner> specGetList(String keyWords) {
        // 容错：keyWords为null时传空字符串，避免XML中判断失败
        String searchKey = (keyWords == null || keyWords.isEmpty()) ? "" : keyWords;
        // 调用XML中的getList方法
        return bannerMapper.getList(searchKey);
    }
}