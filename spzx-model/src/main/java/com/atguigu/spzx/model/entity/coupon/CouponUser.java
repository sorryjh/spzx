package com.atguigu.spzx.model.entity.coupon;

import com.atguigu.spzx.model.entity.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Schema(description = "CouponUser")
public class CouponUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "优惠券id")
    private Long couponId;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "优惠券类型【1->满减 2->折扣】")
    private Integer couponType;

    @Schema(description = "减免金额")
    private BigDecimal amount;

    @Schema(description = "折扣比例")
    private BigDecimal discount;

    @Schema(description = "使用门槛金额")
    private BigDecimal minAmount;

    @Schema(description = "使用状态【0->未使用 1->已使用 2->已过期】")
    private Integer useStatus;

    @Schema(description = "使用时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date useTime;

    @Schema(description = "订单id")
    private Long orderId;

    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
