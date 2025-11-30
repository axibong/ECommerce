package com.ecommerce.datagenerator.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum GenerationType {
    RANDOM(0,"随机"),
    FIXED(1,"固定");
    private final int code;
    private final String desc;
    GenerationType(int code,String desc){
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static GenerationType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (GenerationType value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return null;
    }

    /**
     * 从字符串转换为枚举（支持大小写不敏感）
     * JSON反序列化时会自动调用此方法
     */
    @JsonCreator
    public static GenerationType fromString(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        String trimmed = str.trim();
        // 尝试按名称匹配（大小写不敏感）
        for (GenerationType value : values()) {
            if (value.name().equalsIgnoreCase(trimmed)) {
                return value;
            }
        }
        // 尝试按描述匹配
        for (GenerationType value : values()) {
            if (value.desc.equals(trimmed)) {
                return value;
            }
        }
        // 尝试按小写匹配（兼容旧格式）
        if ("random".equalsIgnoreCase(trimmed)) {
            return RANDOM;
        }
        if ("fixed".equalsIgnoreCase(trimmed)) {
            return FIXED;
        }
        return null;
    }
}
