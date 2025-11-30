package com.ecommerce.datagenerator.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.datagenerator.enums.BooleanEnum;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收货地址实体类
 */
@Data
@TableName("addresses")
public class Address {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String receiverName;
    private String receiverPhone;
    private String province;
    private String city;
    private String district;
    private String detailAddress;
    private String postalCode;
    private BooleanEnum isDefault; // 0-否，1-是
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

