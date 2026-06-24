package com.atguigu.spzx.user.controller;

import com.atguigu.spzx.model.entity.user.UserBrowseHistory;
import com.atguigu.spzx.model.vo.common.Result;
import com.atguigu.spzx.model.vo.common.ResultCodeEnum;
import com.atguigu.spzx.user.service.UserBrowseHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户浏览历史接口")
@RestController
@RequestMapping(value = "/api/user/browseHistory")
public class UserBrowseHistoryController {

    @Autowired
    private UserBrowseHistoryService userBrowseHistoryService;

    @Operation(summary = "添加浏览历史")
    @GetMapping("auth/add/{skuId}")
    public Result addHistory(@PathVariable Long skuId) {
        userBrowseHistoryService.addHistory(skuId);
        return Result.build(null, ResultCodeEnum.SUCCESS);
    }

    @Operation(summary = "浏览历史列表")
    @GetMapping("auth/list")
    public Result<List<UserBrowseHistory>> getHistoryList() {
        List<UserBrowseHistory> list = userBrowseHistoryService.getHistoryList();
        return Result.build(list, ResultCodeEnum.SUCCESS);
    }
}