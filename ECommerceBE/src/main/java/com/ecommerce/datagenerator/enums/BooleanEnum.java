package com.ecommerce.datagenerator.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum BooleanEnum {
    NO(0, "否"),
    YES(1, "是");

    @EnumValue
    private final int code;
    private final String desc;

    BooleanEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static BooleanEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (BooleanEnum value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return null;
    }
}

