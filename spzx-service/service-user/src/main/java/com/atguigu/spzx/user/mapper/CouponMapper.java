package com.atguigu.spzx.user.mapper;

import com.atguigu.spzx.model.entity.coupon.Coupon;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CouponMapper {

    List<Coupon> findNewUserCoupons();
}
