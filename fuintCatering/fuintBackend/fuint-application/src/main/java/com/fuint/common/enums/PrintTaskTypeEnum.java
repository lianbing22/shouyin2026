package com.fuint.common.enums;

public enum PrintTaskTypeEnum {
    CUSTOMER_RECEIPT("CUSTOMER_RECEIPT"),
    KITCHEN_TICKET("KITCHEN_TICKET");

    private final String key;

    PrintTaskTypeEnum(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
