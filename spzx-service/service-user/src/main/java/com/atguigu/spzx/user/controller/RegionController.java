package com.atguigu.spzx.user.controller;

import com.atguigu.spzx.model.entity.base.Region;
import com.atguigu.spzx.model.vo.common.Result;
import com.atguigu.spzx.model.vo.common.ResultCodeEnum;
import com.atguigu.spzx.user.service.RegionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "地区管理")
@RestController
@RequestMapping("api/user/region/")
public class RegionController {

    @Autowired
    private RegionService regionService;

    @Operation(summary = "根据父级地区编码查询地区列表")
    @GetMapping("findByParentCode/{parentCode}")
    public Result<List<Region>> findByParentCode(@PathVariable Long parentCode) {
        List<Region> regionList = regionService.findRegionByParentCode(parentCode);
        return Result.build(regionList, ResultCodeEnum.SUCCESS);
    }
}
