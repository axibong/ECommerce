package com.ecommerce.datagenerator.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ProductStatusEnum {
    OFFLINE(0, "下架"),
    ONLINE(1, "上架");

    @EnumValue
    private final int code;
    private final String desc;

    ProductStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static ProductStatusEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProductStatusEnum value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return null;
    }
}

