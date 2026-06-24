package com.atguigu.spzx.feign.user;

import com.atguigu.spzx.model.entity.coupon.CouponUser;
import com.atguigu.spzx.model.entity.user.UserAddress;
import com.atguigu.spzx.model.vo.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(value = "service-user")
public interface UserFeignClient {

    @GetMapping("/api/user/userAddress/getUserAddress/{id}")
    public abstract UserAddress getUserAddress(@PathVariable("id") Long id) ;

    @GetMapping("/api/user/coupon/inner/getUnusedByUserId/{userId}")
    public abstract List<CouponUser> getUnusedCoupons(@PathVariable("userId") Long userId);

    @GetMapping("/api/user/coupon/inner/getById/{id}")
    public abstract CouponUser getCouponUserById(@PathVariable("id") Long id);

    @PostMapping("/api/user/coupon/inner/useCoupon")
    public abstract void useCoupon(@RequestParam("couponUserId") Long couponUserId, @RequestParam("orderId") Long orderId);

    @GetMapping("/api/user/userInfo/inner/getUserBehaviorSkuIds/{userId}")
    public abstract Map<String, List<Long>> getUserBehaviorSkuIds(@PathVariable("userId") Long userId);

}
