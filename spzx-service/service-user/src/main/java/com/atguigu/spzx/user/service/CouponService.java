package com.atguigu.spzx.user.service;

import com.atguigu.spzx.model.entity.coupon.Coupon;
import com.atguigu.spzx.model.entity.coupon.CouponUser;

import java.util.List;

public interface CouponService {

    void assignNewUserCoupons(Long userId);

    List<CouponUser> getMyCoupons(Long userId);

    CouponUser getCouponById(Long id);

    void useCoupon(Long couponUserid, Long orderId);

    boolean hasClaimedNewUserCoupons(Long userId);

    List<Coupon> getNewUserCouponTemplates();
}
