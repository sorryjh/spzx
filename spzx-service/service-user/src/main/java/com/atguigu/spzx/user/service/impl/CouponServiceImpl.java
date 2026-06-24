package com.atguigu.spzx.user.service.impl;

import com.atguigu.spzx.model.entity.coupon.Coupon;
import com.atguigu.spzx.model.entity.coupon.CouponUser;
import com.atguigu.spzx.user.mapper.CouponMapper;
import com.atguigu.spzx.user.mapper.CouponUserMapper;
import com.atguigu.spzx.user.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class CouponServiceImpl implements CouponService {

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private CouponUserMapper couponUserMapper;

    @Override
    public void assignNewUserCoupons(Long userId) {
        List<Coupon> coupons = couponMapper.findNewUserCoupons();
        for (Coupon coupon : coupons) {
            CouponUser exist = couponUserMapper.getByUserIdAndCouponId(userId, coupon.getId());
            if (exist != null) {
                continue;
            }
            CouponUser couponUser = new CouponUser();
            couponUser.setUserId(userId);
            couponUser.setCouponId(coupon.getId());
            couponUser.setCouponName(coupon.getCouponName());
            couponUser.setCouponType(coupon.getCouponType());
            couponUser.setAmount(coupon.getAmount());
            couponUser.setDiscount(coupon.getDiscount());
            couponUser.setMinAmount(coupon.getMinAmount());
            couponUser.setUseStatus(0);
            couponUser.setStartTime(coupon.getStartTime());
            couponUser.setEndTime(coupon.getEndTime());
            couponUserMapper.save(couponUser);
        }
    }

    @Override
    public List<CouponUser> getMyCoupons(Long userId) {
        return couponUserMapper.findUnusedByUserId(userId);
    }

    @Override
    public CouponUser getCouponById(Long id) {
        return couponUserMapper.getById(id);
    }

    @Override
    public void useCoupon(Long couponUserId, Long orderId) {
        CouponUser couponUser = couponUserMapper.getById(couponUserId);
        if (couponUser == null || couponUser.getUseStatus() != 0) {
            return;
        }
        couponUser.setUseStatus(1);
        couponUser.setUseTime(new Date());
        couponUser.setOrderId(orderId);
        couponUserMapper.updateById(couponUser);
    }

    @Override
    public boolean hasClaimedNewUserCoupons(Long userId) {
        List<Coupon> coupons = couponMapper.findNewUserCoupons();
        if (coupons.isEmpty()) {
            return true;
        }
        CouponUser exist = couponUserMapper.getByUserIdAndCouponId(userId, coupons.get(0).getId());
        return exist != null;
    }

    @Override
    public List<Coupon> getNewUserCouponTemplates() {
        return couponMapper.findNewUserCoupons();
    }
}
