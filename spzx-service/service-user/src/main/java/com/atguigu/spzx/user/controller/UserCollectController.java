package com.atguigu.spzx.user.controller;

import com.atguigu.spzx.model.entity.user.UserCollect;
import com.atguigu.spzx.model.vo.common.Result;
import com.atguigu.spzx.model.vo.common.ResultCodeEnum;
import com.atguigu.spzx.user.service.UserCollectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户收藏接口")
@RestController
@RequestMapping(value = "/api/user/collect")
public class UserCollectController {

    @Autowired
    private UserCollectService userCollectService;

    @Operation(summary = "添加收藏")
    @GetMapping("auth/add/{skuId}")
    public Result addCollect(@PathVariable Long skuId) {
        userCollectService.addCollect(skuId);
        return Result.build(null, ResultCodeEnum.SUCCESS);
    }

    @Operation(summary = "取消收藏")
    @GetMapping("auth/cancel/{skuId}")
    public Result cancelCollect(@PathVariable Long skuId) {
        userCollectService.cancelCollect(skuId);
        return Result.build(null, ResultCodeEnum.SUCCESS);
    }

    @Operation(summary = "是否已收藏")
    @GetMapping("auth/isCollected/{skuId}")
    public Result<Boolean> isCollected(@PathVariable Long skuId) {
        boolean collected = userCollectService.isCollected(skuId);
        return Result.build(collected, ResultCodeEnum.SUCCESS);
    }

    @Operation(summary = "收藏列表")
    @GetMapping("auth/list")
    public Result<List<UserCollect>> getCollectList() {
        List<UserCollect> list = userCollectService.getCollectList();
        return Result.build(list, ResultCodeEnum.SUCCESS);
    }
}