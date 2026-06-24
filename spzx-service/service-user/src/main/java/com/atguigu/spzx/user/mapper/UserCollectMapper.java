package com.atguigu.spzx.user.mapper;

import com.atguigu.spzx.model.entity.user.UserCollect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserCollectMapper {

    void save(UserCollect userCollect);

    void deleteByUserIdAndSkuId(@Param("userId") Long userId, @Param("skuId") Long skuId);

    UserCollect getByUserIdAndSkuId(@Param("userId") Long userId, @Param("skuId") Long skuId);

    List<UserCollect> findPageByUserId(@Param("userId") Long userId);
}
