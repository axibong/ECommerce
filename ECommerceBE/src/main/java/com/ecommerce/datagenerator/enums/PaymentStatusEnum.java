package com.ecommerce.datagenerator.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum PaymentStatusEnum {
    PENDING(0, "待支付"),
    SUCCESS(1, "支付成功"),
    FAILED(2, "支付失败"),
    REFUNDED(3, "已退款");

    @EnumValue
    private final int code;
    private final String desc;

    PaymentStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static PaymentStatusEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PaymentStatusEnum value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return null;
    }
}

