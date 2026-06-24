package com.atguigu.spzx.user.mapper;

import com.atguigu.spzx.model.entity.base.Region;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RegionMapper {

    List<Region> findRegionByParentCode(@Param("parentCode") Long parentCode);
}
