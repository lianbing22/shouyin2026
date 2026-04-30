package com.fuint.common.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class GrowthRewardPageParam extends PageParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("活动ID")
    private Integer activityId;

    @ApiModelProperty("渠道ID")
    private Integer channelId;

    @ApiModelProperty("用户ID")
    private Integer userId;

    @ApiModelProperty("订单ID")
    private Integer orderId;

    @ApiModelProperty("奖励类型")
    private String rewardType;

    @ApiModelProperty("奖励状态")
    private String rewardStatus;
}
