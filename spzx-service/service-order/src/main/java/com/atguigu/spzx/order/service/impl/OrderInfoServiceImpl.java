package com.atguigu.spzx.order.service.impl;

import com.atguigu.spzx.common.exception.GuiguException;
import com.atguigu.spzx.feign.cart.CartFeignClient;
import com.atguigu.spzx.feign.product.ProductFeignClient;
import com.atguigu.spzx.feign.user.UserFeignClient;
import com.atguigu.spzx.model.dto.h5.OrderInfoDto;
import com.atguigu.spzx.model.dto.product.SkuSaleDto;
import com.atguigu.spzx.model.entity.coupon.CouponUser;
import com.atguigu.spzx.model.entity.h5.CartInfo;
import com.atguigu.spzx.model.entity.order.OrderInfo;
import com.atguigu.spzx.model.entity.order.OrderItem;
import com.atguigu.spzx.model.entity.order.OrderLog;
import com.atguigu.spzx.model.entity.product.ProductSku;
import com.atguigu.spzx.model.entity.user.UserAddress;
import com.atguigu.spzx.model.entity.user.UserInfo;
import com.atguigu.spzx.model.vo.common.ResultCodeEnum;
import com.atguigu.spzx.model.vo.h5.TradeVo;
import com.atguigu.spzx.order.mapper.OrderInfoMapper;
import com.atguigu.spzx.order.mapper.OrderItemMapper;
import com.atguigu.spzx.order.mapper.OrderLogMapper;
import com.atguigu.spzx.order.service.OrderInfoService;
import com.atguigu.spzx.utils.AuthContextUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.xiaoymin.knife4j.core.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class OrderInfoServiceImpl implements OrderInfoService {
    @Autowired
    private CartFeignClient cartFeignClient ;

    @Autowired
    private ProductFeignClient productFeignClient;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private OrderLogMapper orderLogMapper;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public TradeVo getTrade() {

        // 获取当前登录的用户的id
        Long userId = AuthContextUtil.getUserInfo().getId();

        // 获取选中的购物项列表数据
        List<CartInfo> cartInfoList = cartFeignClient.getAllCkecked() ;
        List<OrderItem> orderItemList = new ArrayList<>();
        for (CartInfo cartInfo : cartInfoList) {        // 将购物项数据转换成功订单明细数据
            OrderItem orderItem = new OrderItem();
            orderItem.setSkuId(cartInfo.getSkuId());
            orderItem.setSkuName(cartInfo.getSkuName());
            orderItem.setSkuNum(cartInfo.getSkuNum());
            orderItem.setSkuPrice(cartInfo.getCartPrice());
            orderItem.setThumbImg(cartInfo.getImgUrl());
            orderItemList.add(orderItem);
        }

        // 计算总金额
        BigDecimal totalAmount = new BigDecimal(0);
        for(OrderItem orderItem : orderItemList) {
            totalAmount = totalAmount.add(orderItem.getSkuPrice().multiply(new BigDecimal(orderItem.getSkuNum())));
        }

        // 获取用户可用优惠券
        List<CouponUser> usableCouponList = new ArrayList<>();
        try {
            usableCouponList = userFeignClient.getUnusedCoupons(userId);
            if (usableCouponList == null) {
                usableCouponList = new ArrayList<>();
            }
            final BigDecimal amount = totalAmount;
            usableCouponList = usableCouponList.stream()
                    .filter(c -> c.getMinAmount() == null || amount.compareTo(c.getMinAmount()) >= 0)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            usableCouponList = new ArrayList<>();
        }

        TradeVo tradeVo = new TradeVo();
        tradeVo.setTotalAmount(totalAmount);
        tradeVo.setOrderItemList(orderItemList);
        tradeVo.setUsableCouponList(usableCouponList);
        return tradeVo;

    }
    //业务接口实现
    @Transactional
    @Override
    public OrderInfo submitOrder(OrderInfoDto orderInfoDto) {
        // 数据校验
        List<OrderItem> orderItemList = orderInfoDto.getOrderItemList();
        if (CollectionUtils.isEmpty(orderItemList)) {
            throw new GuiguException(ResultCodeEnum.DATA_ERROR);
        }

        for (OrderItem orderItem : orderItemList) {
            ProductSku productSku = productFeignClient.getBySkuId(orderItem.getSkuId());
            if(null == productSku) {
                throw new GuiguException(ResultCodeEnum.DATA_ERROR);
            }
            //校验库存
            if(orderItem.getSkuNum().intValue() > productSku.getStockNum().intValue()) {
                throw new GuiguException(ResultCodeEnum.STOCK_LESS);
            }
        }

        // 构建订单数据，保存订单
        UserInfo userInfo = AuthContextUtil.getUserInfo();
        OrderInfo orderInfo = new OrderInfo();
        //订单编号
        orderInfo.setOrderNo(String.valueOf(System.currentTimeMillis()));
        //用户id
        orderInfo.setUserId(userInfo.getId());
        //用户昵称
        orderInfo.setNickName(userInfo.getNickName());
        //用户收货地址信息
        UserAddress userAddress = userFeignClient.getUserAddress(orderInfoDto.getUserAddressId());
        orderInfo.setReceiverName(userAddress.getName());
        orderInfo.setReceiverPhone(userAddress.getPhone());
        orderInfo.setReceiverTagName(userAddress.getTagName());
        orderInfo.setReceiverProvince(userAddress.getProvinceCode());
        orderInfo.setReceiverCity(userAddress.getCityCode());
        orderInfo.setReceiverDistrict(userAddress.getDistrictCode());
        orderInfo.setReceiverAddress(userAddress.getFullAddress());
        //订单金额
        BigDecimal totalAmount = new BigDecimal(0);
        for (OrderItem orderItem : orderItemList) {
            totalAmount = totalAmount.add(orderItem.getSkuPrice().multiply(new BigDecimal(orderItem.getSkuNum())));
        }
        orderInfo.setOriginalTotalAmount(totalAmount);

        // 优惠券处理
        BigDecimal couponAmount = BigDecimal.ZERO;
        Long couponId = orderInfoDto.getCouponId();
        if (couponId != null && couponId > 0) {
            CouponUser couponUser = userFeignClient.getCouponUserById(couponId);
            if (couponUser == null || couponUser.getUseStatus() != 0) {
                throw new GuiguException(ResultCodeEnum.DATA_ERROR);
            }
            if (couponUser.getMinAmount() != null && totalAmount.compareTo(couponUser.getMinAmount()) < 0) {
                throw new GuiguException(ResultCodeEnum.DATA_ERROR);
            }
            if (couponUser.getCouponType() == 1) {
                couponAmount = couponUser.getAmount();
            } else if (couponUser.getCouponType() == 2) {
                couponAmount = totalAmount.multiply(BigDecimal.ONE.subtract(couponUser.getDiscount()));
                couponAmount = couponAmount.setScale(2, BigDecimal.ROUND_HALF_UP);
            }
            if (couponAmount.compareTo(totalAmount) > 0) {
                couponAmount = totalAmount;
            }
            orderInfo.setCouponId(couponId);
        }
        orderInfo.setCouponAmount(couponAmount);
        orderInfo.setTotalAmount(totalAmount.subtract(couponAmount));
        orderInfo.setFeightFee(orderInfoDto.getFeightFee());
        orderInfo.setPayType(2);
        orderInfo.setOrderStatus(0);
        orderInfoMapper.save(orderInfo);

        //保存订单明细
        for (OrderItem orderItem : orderItemList) {
            orderItem.setOrderId(orderInfo.getId());
            orderItemMapper.save(orderItem);
        }

        //记录日志
        OrderLog orderLog = new OrderLog();
        orderLog.setOrderId(orderInfo.getId());
        orderLog.setProcessStatus(0);
        orderLog.setNote("提交订单");
        orderLogMapper.save(orderLog);

        // 标记优惠券为已使用
        if (couponId != null && couponId > 0) {
            try {
                userFeignClient.useCoupon(couponId, orderInfo.getId());
            } catch (Exception e) {
                // ignore
            }
        }

        // 远程调用service-cart微服务接口清空购物车数据
        cartFeignClient.deleteChecked();

        redisTemplate.opsForValue().set("latestOrderNo:" + userInfo.getId(), orderInfo.getOrderNo(), 5, TimeUnit.MINUTES);

        return orderInfo;
    }

    @Override
    public OrderInfo getOrderInfo(Long orderId) {
        return orderInfoMapper.getById(orderId);
    }

    @Override
    public TradeVo buy(Long skuId) {
        // 查询商品
        ProductSku productSku = productFeignClient.getBySkuId(skuId);
        List<OrderItem> orderItemList = new ArrayList<>();
        OrderItem orderItem = new OrderItem();
        orderItem.setSkuId(skuId);
        orderItem.setSkuName(productSku.getSkuName());
        orderItem.setSkuNum(1);
        orderItem.setSkuPrice(productSku.getSalePrice());
        orderItem.setThumbImg(productSku.getThumbImg());
        orderItemList.add(orderItem);

        // 计算总金额
        BigDecimal totalAmount = productSku.getSalePrice();

        // 获取用户可用优惠券
        Long userId = AuthContextUtil.getUserInfo().getId();
        List<CouponUser> usableCouponList = new ArrayList<>();
        try {
            usableCouponList = userFeignClient.getUnusedCoupons(userId);
            if (usableCouponList == null) {
                usableCouponList = new ArrayList<>();
            }
            final BigDecimal amount = totalAmount;
            usableCouponList = usableCouponList.stream()
                    .filter(c -> c.getMinAmount() == null || amount.compareTo(c.getMinAmount()) >= 0)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            usableCouponList = new ArrayList<>();
        }

        TradeVo tradeVo = new TradeVo();
        tradeVo.setTotalAmount(totalAmount);
        tradeVo.setOrderItemList(orderItemList);
        tradeVo.setUsableCouponList(usableCouponList);

        // 返回
        return tradeVo;
    }

    @Override
    public PageInfo<OrderInfo> findUserPage(Integer page, Integer limit, Integer orderStatus) {
        PageHelper.startPage(page, limit);
        Long userId = AuthContextUtil.getUserInfo().getId();
        List<OrderInfo> orderInfoList = orderInfoMapper.findUserPage(userId, orderStatus);

        orderInfoList.forEach(orderInfo -> {
            List<OrderItem> orderItem = orderItemMapper.findByOrderId(orderInfo.getId());
            orderInfo.setOrderItemList(orderItem);
        });

        return new PageInfo<>(orderInfoList);
    }
    @Override
    public OrderInfo getByOrderNo(String orderNo) {
        OrderInfo orderInfo = orderInfoMapper.getByOrderNo(orderNo);
        if (orderInfo == null) {
            throw new GuiguException(ResultCodeEnum.DATA_ERROR);
        }
        List<OrderItem> orderItem = orderItemMapper.findByOrderId(orderInfo.getId());
        orderInfo.setOrderItemList(orderItem);
        return orderInfo;
    }
    @Transactional
    @Override
    public void updateOrderStatus(String orderNo, Integer orderStatus) {
        OrderInfo orderInfo = orderInfoMapper.getByOrderNo(orderNo);
        if (orderInfo == null) {
            throw new GuiguException(ResultCodeEnum.DATA_ERROR);
        }
        orderInfo.setOrderStatus(1);
        orderInfo.setPayType(orderStatus);
        orderInfo.setPaymentTime(new Date());
        orderInfoMapper.updateById(orderInfo);

        List<OrderItem> orderItems = orderItemMapper.findByOrderId(orderInfo.getId());
        if (!CollectionUtils.isEmpty(orderItems)) {
            List<SkuSaleDto> skuSaleDtoList = orderItems.stream().map(item -> {
                SkuSaleDto skuSaleDto = new SkuSaleDto();
                skuSaleDto.setSkuId(item.getSkuId());
                skuSaleDto.setNum(item.getSkuNum());
                return skuSaleDto;
            }).collect(Collectors.toList());
            productFeignClient.updateSkuSaleNum(skuSaleDtoList);
        }

        OrderLog orderLog = new OrderLog();
        orderLog.setOrderId(orderInfo.getId());
        orderLog.setProcessStatus(1);
        orderLog.setNote("虚拟支付成功");
        orderLogMapper.save(orderLog);
    }
}

