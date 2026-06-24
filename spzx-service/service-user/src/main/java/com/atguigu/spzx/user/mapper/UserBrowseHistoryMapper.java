package com.atguigu.spzx.user.mapper;

import com.atguigu.spzx.model.entity.user.UserBrowseHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserBrowseHistoryMapper {

    void save(UserBrowseHistory userBrowseHistory);

    void deleteByUserIdAndSkuId(@Param("userId") Long userId, @Param("skuId") Long skuId);

    List<UserBrowseHistory> findPageByUserId(@Param("userId") Long userId);
}
