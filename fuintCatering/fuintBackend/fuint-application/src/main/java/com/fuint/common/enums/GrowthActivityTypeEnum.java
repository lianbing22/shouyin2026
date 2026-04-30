package com.fuint.common.enums;

import com.fuint.common.dto.common.ParamDto;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum GrowthActivityTypeEnum {

    INVITE("INVITE", "邀请裂变"),
    ORDER("ORDER", "订单增长"),
    REGISTER("REGISTER", "注册转化"),
    SHARE("SHARE", "分享传播"),
    STAMP("STAMP", "集章卡"),
    MEMBER_DAY("MEMBER_DAY", "会员日"),
    BIRTHDAY("BIRTHDAY", "生日券"),
    NEW_PRODUCT("NEW_PRODUCT", "新品券包");

    private String key;

    private String value;

    GrowthActivityTypeEnum(String key, String value) {
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public static List<ParamDto> getTypeList(String... excludedKeys) {
        List<String> excludedKeySet = Arrays.asList(excludedKeys);
        return Arrays.stream(GrowthActivityTypeEnum.values())
                .filter(item -> !excludedKeySet.contains(item.getKey()))
                .map(item -> new ParamDto(item.getKey(), item.getValue(), item.getValue()))
                .collect(Collectors.toList());
    }
}
