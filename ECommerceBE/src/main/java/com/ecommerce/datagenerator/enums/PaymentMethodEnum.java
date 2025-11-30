package com.ecommerce.datagenerator.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum PaymentMethodEnum {
    ALIPAY("alipay", "支付宝"),
    WECHAT("wechat", "微信"),
    BALANCE("balance", "余额");

    @EnumValue
    private final String code;
    private final String desc;

    PaymentMethodEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static PaymentMethodEnum fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (PaymentMethodEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}

