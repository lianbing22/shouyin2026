package com.fuint.common.enums;

public enum PrintTaskStatusEnum {
    WAITING("WAITING"),
    SUCCESS("SUCCESS"),
    FAILED("FAILED");

    private final String key;

    PrintTaskStatusEnum(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
