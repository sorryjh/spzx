package com.atguigu.spzx.user.controller;

import com.atguigu.spzx.model.entity.coupon.Coupon;
import com.atguigu.spzx.model.entity.coupon.CouponUser;
import com.atguigu.spzx.model.vo.common.Result;
import com.atguigu.spzx.model.vo.common.ResultCodeEnum;
import com.atguigu.spzx.user.service.CouponService;
import com.atguigu.spzx.utils.AuthContextUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户优惠券接口")
@RestController
@RequestMapping(value = "/api/user/coupon")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @Operation(summary = "获取新用户优惠券模板")
    @GetMapping("newUserCoupons")
    public Result<List<Coupon>> getNewUserCouponTemplates() {
        List<Coupon> list = couponService.getNewUserCouponTemplates();
        return Result.build(list, ResultCodeEnum.SUCCESS);
    }

    @Operation(summary = "获取我的优惠券列表")
    @GetMapping("auth/list")
    public Result<List<CouponUser>> getMyCoupons() {
        Long userId = AuthContextUtil.getUserInfo().getId();
        List<CouponUser> list = couponService.getMyCoupons(userId);
        return Result.build(list, ResultCodeEnum.SUCCESS);
    }

    @Operation(summary = "根据id获取优惠券详情")
    @GetMapping("auth/{id}")
    public Result<CouponUser> getCouponById(@PathVariable Long id) {
        CouponUser couponUser = couponService.getCouponById(id);
        return Result.build(couponUser, ResultCodeEnum.SUCCESS);
    }

    @Operation(summary = "领取新用户优惠券")
    @PostMapping("auth/claimNewUserCoupons")
    public Result<List<CouponUser>> claimNewUserCoupons() {
        Long userId = AuthContextUtil.getUserInfo().getId();
        couponService.assignNewUserCoupons(userId);
        List<CouponUser> list = couponService.getMyCoupons(userId);
        return Result.build(list, ResultCodeEnum.SUCCESS);
    }

    @Operation(summary = "检查是否已领取新用户优惠券")
    @GetMapping("auth/checkClaimed")
    public Result<Boolean> checkClaimed() {
        Long userId = AuthContextUtil.getUserInfo().getId();
        boolean claimed = couponService.hasClaimedNewUserCoupons(userId);
        return Result.build(claimed, ResultCodeEnum.SUCCESS);
    }

    @Operation(summary = "内部接口-获取用户未使用优惠券")
    @GetMapping("inner/getUnusedByUserId/{userId}")
    public List<CouponUser> getUnusedByUserId(@PathVariable Long userId) {
        return couponService.getMyCoupons(userId);
    }

    @Operation(summary = "内部接口-根据id获取优惠券")
    @GetMapping("inner/getById/{id}")
    public CouponUser getInnerCouponById(@PathVariable Long id) {
        return couponService.getCouponById(id);
    }

    @Operation(summary = "内部接口-使用优惠券")
    @PostMapping("inner/useCoupon")
    public void useCoupon(@RequestParam Long couponUserId, @RequestParam Long orderId) {
        couponService.useCoupon(couponUserId, orderId);
    }
}
