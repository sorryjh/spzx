package com.atguigu.spzx.user.mapper;

import com.atguigu.spzx.model.entity.coupon.CouponUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CouponUserMapper {

    void save(CouponUser couponUser);

    List<CouponUser> findUnusedByUserId(@Param("userId") Long userId);

    CouponUser getById(@Param("id") Long id);

    void updateById(CouponUser couponUser);

    CouponUser getByUserIdAndCouponId(@Param("userId") Long userId, @Param("couponId") Long couponId);
}
