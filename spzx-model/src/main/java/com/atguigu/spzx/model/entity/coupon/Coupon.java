package com.atguigu.spzx.model.entity.coupon;

import com.atguigu.spzx.model.entity.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Schema(description = "Coupon")
public class Coupon extends BaseEntity {

    private static final long serialVersionUID = 1L;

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

    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @Schema(description = "状态【0->未启用 1->启用】")
    private Integer status;
}
