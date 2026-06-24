package com.atguigu.spzx.product.controller;

import com.alibaba.fastjson.JSON;
import com.atguigu.spzx.model.entity.product.Category;
import com.atguigu.spzx.model.entity.product.ProductSku;
import com.atguigu.spzx.model.entity.user.UserInfo;
import com.atguigu.spzx.model.vo.common.Result;
import com.atguigu.spzx.model.vo.common.ResultCodeEnum;
import com.atguigu.spzx.model.vo.h5.IndexVo;
import com.atguigu.spzx.product.service.CategoryService;
import com.atguigu.spzx.product.service.ProductService;
import com.atguigu.spzx.product.service.RecommendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Tag(name = "首页接口管理")
@RestController
@RequestMapping(value="/api/product/index")
@SuppressWarnings({"unchecked", "rawtypes"})
public class IndexController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private RecommendService recommendService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Operation(summary = "获取首页数据")
    @GetMapping
    public Result<IndexVo> findData(HttpServletRequest request){
        List<Category> categoryList = categoryService.findOneCategory();
        List<ProductSku> hotList = productService.findProductSkuSale();

        List<ProductSku> recommendList = null;
        String token = request.getHeader("token");
        if (token != null && !token.isEmpty()) {
            String userJson = redisTemplate.opsForValue().get("user:spzx:" + token);
            if (userJson != null) {
                UserInfo userInfo = JSON.parseObject(userJson, UserInfo.class);
                if (userInfo != null && userInfo.getId() != null) {
                    try {
                        recommendList = recommendService.getRecommendProductSkuList(userInfo.getId());
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        List<ProductSku> finalList;
        if (recommendList != null && !recommendList.isEmpty()) {
            Set<Long> addedIds = new LinkedHashSet<>();
            finalList = new ArrayList<>();
            for (ProductSku sku : recommendList) {
                if (addedIds.add(sku.getId())) {
                    finalList.add(sku);
                }
            }
            for (ProductSku sku : hotList) {
                if (addedIds.add(sku.getId())) {
                    finalList.add(sku);
                }
            }
        } else {
            finalList = hotList;
        }

        IndexVo indexvo = new IndexVo();
        indexvo.setCategoryList(categoryList);
        indexvo.setProductSkuList(finalList);
        return Result.build(indexvo, ResultCodeEnum.SUCCESS);
    }
}
