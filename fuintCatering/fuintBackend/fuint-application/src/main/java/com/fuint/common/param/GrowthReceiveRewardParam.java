package com.fuint.common.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class GrowthReceiveRewardParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("活动ID")
    private Integer activityId;

    @ApiModelProperty("触发事件 SHARE/NEW_USER/BIRTHDAY/NEW_PRODUCT/MEMBER_DAY")
    private String eventType;

    @ApiModelProperty("渠道编码")
    private String channelCode;

    @ApiModelProperty("归因串 activity.channel.user")
    private String spm;

    @ApiModelProperty("分享人ID")
    private String shareId;
}
