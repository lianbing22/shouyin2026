package com.fuint.common.dto.growth;

import com.alibaba.fastjson.JSON;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class GrowthRewardConfigDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("邀请人奖励")
    private RewardItem invitorReward;

    @ApiModelProperty("被邀请人奖励")
    private RewardItem inviteeReward;

    @ApiModelProperty("每次获得章数")
    private Integer stampsEarned;

    @ApiModelProperty("集章完成奖励")
    private RewardItem completionReward;

    @Data
    public static class RewardItem implements Serializable {
        private static final long serialVersionUID = 1L;

        @ApiModelProperty("奖励类型 POINT/COUPON/BALANCE")
        private String type;

        @ApiModelProperty("积分数量")
        private Integer point;

        @ApiModelProperty("优惠券ID")
        private Integer couponId;

        @ApiModelProperty("金额")
        private BigDecimal amount;

        @ApiModelProperty("描述")
        private String description;
    }

    public static GrowthRewardConfigDto fromJson(String rewardJson) {
        if (rewardJson == null || rewardJson.isEmpty()) {
            return new GrowthRewardConfigDto();
        }
        try {
            return JSON.parseObject(rewardJson, GrowthRewardConfigDto.class);
        } catch (Exception e) {
            return new GrowthRewardConfigDto();
        }
    }
}
