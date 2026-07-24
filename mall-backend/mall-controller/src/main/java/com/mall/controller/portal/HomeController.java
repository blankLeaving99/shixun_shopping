package com.mall.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.model.entity.*;
import com.mall.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "首页接口")
@RestController
@RequestMapping("/api/portal/home")
@RequiredArgsConstructor
public class HomeController {

    private final BannerService bannerService;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final SpuService spuService;
    private final NoticeService noticeService;
    private final BrandService brandService;
    private final SeckillSessionService seckillSessionService;

    @Operation(summary = "获取首页数据")
    @GetMapping("/data")
    public Result<Map<String, Object>> getHomeData() {
        Map<String, Object> data = new HashMap<>();

        // 轮播图
        LambdaQueryWrapper<Banner> bannerWrapper = new LambdaQueryWrapper<>();
        bannerWrapper.eq(Banner::getStatus, 1).orderByAsc(Banner::getSort);
        data.put("banners", bannerService.list(bannerWrapper));

        // 分类 (TOP 10)
        LambdaQueryWrapper<Category> categoryWrapper = new LambdaQueryWrapper<>();
        categoryWrapper.eq(Category::getStatus, 1)
                       .eq(Category::getLevel, 1)
                       .orderByAsc(Category::getSort)
                       .last("LIMIT 10");
        data.put("categories", categoryService.list(categoryWrapper));

        // 品牌
        LambdaQueryWrapper<Brand> brandWrapper = new LambdaQueryWrapper<>();
        brandWrapper.eq(Brand::getStatus, 1).orderByAsc(Brand::getSort).last("LIMIT 10");
        data.put("brands", brandService.list(brandWrapper));

        // 推荐商品
        LambdaQueryWrapper<Spu> recommendWrapper = new LambdaQueryWrapper<>();
        recommendWrapper.eq(Spu::getStatus, 2)
                        .eq(Spu::getIsRecommend, 1)
                        .orderByAsc(Spu::getSort)
                        .last("LIMIT 10");
        data.put("recommendProducts", spuService.list(recommendWrapper));

        // 新品
        LambdaQueryWrapper<Spu> newWrapper = new LambdaQueryWrapper<>();
        newWrapper.eq(Spu::getStatus, 2)
                  .eq(Spu::getIsNew, 1)
                  .orderByAsc(Spu::getSort)
                  .last("LIMIT 10");
        data.put("newProducts", spuService.list(newWrapper));

        // 热销
        LambdaQueryWrapper<Spu> hotWrapper = new LambdaQueryWrapper<>();
        hotWrapper.eq(Spu::getStatus, 2)
                  .orderByDesc(Spu::getTotalSales)
                  .last("LIMIT 10");
        data.put("hotProducts", spuService.list(hotWrapper));

        // 秒杀
        LambdaQueryWrapper<SeckillSession> seckillWrapper = new LambdaQueryWrapper<>();
        seckillWrapper.eq(SeckillSession::getStatus, 1)
                      .le(SeckillSession::getStartTime, java.time.LocalDateTime.now())
                      .ge(SeckillSession::getEndTime, java.time.LocalDateTime.now())
                      .orderByAsc(SeckillSession::getCreateTime)
                      .last("LIMIT 5");
        data.put("seckillSessions", seckillSessionService.list(seckillWrapper));

        // 公告
        LambdaQueryWrapper<Notice> noticeWrapper = new LambdaQueryWrapper<>();
        noticeWrapper.eq(Notice::getStatus, 1)
                     .orderByDesc(Notice::getCreateTime)
                     .last("LIMIT 3");
        data.put("notices", noticeService.list(noticeWrapper));

        return Result.success(data);
    }
}
