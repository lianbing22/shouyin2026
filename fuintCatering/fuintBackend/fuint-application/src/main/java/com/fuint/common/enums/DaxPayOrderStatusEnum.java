package com.fuint.common.enums;

public enum DaxPayOrderStatusEnum {
    CREATED("CREATED"),
    PAYING("PAYING"),
    SUCCESS("SUCCESS"),
    FAILED("FAILED"),
    CLOSED("CLOSED"),
    REFUNDED("REFUNDED");

    private final String key;

    DaxPayOrderStatusEnum(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
