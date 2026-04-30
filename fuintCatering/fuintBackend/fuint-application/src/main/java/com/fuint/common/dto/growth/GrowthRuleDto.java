package com.fuint.common.dto.growth;

import com.alibaba.fastjson.JSON;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class GrowthRuleDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String trigger;
    private Boolean newUserOnly;
    private Integer maxRewardPerInvitor;
    private Integer maxRewardPerInvitee;
    private List<Integer> storeIds;
    private List<Integer> categoryIds;
    private List<String> memberTiers;
    private BigDecimal minOrderAmount;
    private TimeRange timeRange;

    // STAMP specific
    private Integer stampsPerOrder;
    private Integer totalStampsRequired;
    private Integer maxRedemptionsPerUser;
    private Integer validDays;

    // MEMBER_DAY specific
    private Integer memberDayOfWeek;
    private Integer discountCouponId;

    // SHARE specific
    private List<String> shareChannels;
    private Integer maxPerUser;
    private Integer cooldownMinutes;

    // BIRTHDAY specific
    private Integer daysBefore;
    private Integer daysAfter;
    private Integer couponId;
    private Boolean autoSend;

    // NEW_PRODUCT specific
    private List<Integer> goodsIds;
    private List<Integer> couponIds;

    @Data
    public static class TimeRange implements Serializable {
        private Integer startHour;
        private Integer endHour;
        private List<Integer> weekDays;
    }

    public static GrowthRuleDto fromJson(String ruleJson) {
        if (ruleJson == null || ruleJson.isEmpty()) {
            return new GrowthRuleDto();
        }
        try {
            return JSON.parseObject(ruleJson, GrowthRuleDto.class);
        } catch (Exception e) {
            return new GrowthRuleDto();
        }
    }
}
