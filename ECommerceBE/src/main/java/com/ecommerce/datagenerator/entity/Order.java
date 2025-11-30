package com.ecommerce.datagenerator.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.datagenerator.enums.OrderStatusEnum;
import com.ecommerce.datagenerator.enums.PaymentMethodEnum;
import com.ecommerce.datagenerator.enums.PaymentStatusEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 */
@Data
@TableName("orders")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long addressId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private PaymentMethodEnum paymentMethod; // alipay-支付宝，wechat-微信，balance-余额
    private PaymentStatusEnum paymentStatus; // 0-未支付，1-已支付，2-已退款
    private OrderStatusEnum orderStatus; // 0-待付款，1-待发货，2-待收货，3-已完成，4-已取消
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

