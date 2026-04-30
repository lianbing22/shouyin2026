package com.fuint.common.enums;

import com.fuint.common.dto.common.ParamDto;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum GrowthRewardStatusEnum {

    PENDING("PENDING", "待发放"),
    AUDITING("AUDITING", "待审核"),
    GRANTED("GRANTED", "已发放"),
    FAILED("FAILED", "发放失败"),
    CANCELED("CANCELED", "已取消"),
    REVOKED("REVOKED", "已撤销");

    private String key;

    private String value;

    GrowthRewardStatusEnum(String key, String value) {
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public static List<ParamDto> getStatusList(String... excludedKeys) {
        List<String> excludedKeySet = Arrays.asList(excludedKeys);
        return Arrays.stream(GrowthRewardStatusEnum.values())
                .filter(item -> !excludedKeySet.contains(item.getKey()))
                .map(item -> new ParamDto(item.getKey(), item.getValue(), item.getValue()))
                .collect(Collectors.toList());
    }
}
