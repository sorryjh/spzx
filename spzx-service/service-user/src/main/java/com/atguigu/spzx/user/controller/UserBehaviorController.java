package com.atguigu.spzx.user.controller;

import com.atguigu.spzx.model.entity.user.UserBrowseHistory;
import com.atguigu.spzx.model.entity.user.UserCollect;
import com.atguigu.spzx.user.mapper.UserBrowseHistoryMapper;
import com.atguigu.spzx.user.mapper.UserCollectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "用户行为内部接口")
@RestController
@RequestMapping("api/user/userInfo")
public class UserBehaviorController {

    @Autowired
    private UserBrowseHistoryMapper userBrowseHistoryMapper;

    @Autowired
    private UserCollectMapper userCollectMapper;

    @Operation(summary = "获取用户行为SKU数据（内部调用）")
    @GetMapping("inner/getUserBehaviorSkuIds/{userId}")
    public Map<String, List<Long>> getUserBehaviorSkuIds(@PathVariable Long userId) {
        Map<String, List<Long>> result = new HashMap<>();

        List<UserBrowseHistory> browseList = userBrowseHistoryMapper.findPageByUserId(userId);
        List<Long> browseSkuIds = browseList.stream()
                .map(UserBrowseHistory::getSkuId)
                .distinct()
                .limit(50)
                .collect(Collectors.toList());
        result.put("browseSkuIds", browseSkuIds);

        List<UserCollect> collectList = userCollectMapper.findPageByUserId(userId);
        List<Long> collectSkuIds = collectList.stream()
                .map(UserCollect::getSkuId)
                .distinct()
                .collect(Collectors.toList());
        result.put("collectSkuIds", collectSkuIds);

        return result;
    }
}
