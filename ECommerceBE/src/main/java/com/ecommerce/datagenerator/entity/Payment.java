package com.ecommerce.datagenerator.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.datagenerator.enums.PaymentMethodEnum;
import com.ecommerce.datagenerator.enums.PaymentStatusEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付记录实体类
 */
@Data
@TableName("payments")
public class Payment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String paymentNo;
    private PaymentMethodEnum paymentMethod;
    private BigDecimal amount;
    private PaymentStatusEnum status; // 0-待支付，1-支付成功，2-支付失败，3-已退款
    private LocalDateTime payTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

