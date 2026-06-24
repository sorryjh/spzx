package com.atguigu.spzx.user.service;

import com.atguigu.spzx.model.entity.base.Region;

import java.util.List;

public interface RegionService {

    List<Region> findRegionByParentCode(Long parentCode);
}
