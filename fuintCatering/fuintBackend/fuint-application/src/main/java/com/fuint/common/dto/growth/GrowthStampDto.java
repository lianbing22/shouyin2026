package com.fuint.common.dto.growth;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class GrowthStampDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("当前章数")
    private Integer currentStamps;

    @ApiModelProperty("累计获得")
    private Integer totalEarned;

    @ApiModelProperty("累计兑换")
    private Integer totalRedeemed;

    @ApiModelProperty("需要集满章数")
    private Integer totalRequired;

    @ApiModelProperty("最后盖章时间")
    private Date lastStampTime;

    @ApiModelProperty("过期时间")
    private Date expireTime;

    @ApiModelProperty("活动名称")
    private String activityName;

    @ApiModelProperty("活动ID")
    private Integer activityId;

    @ApiModelProperty("用户ID")
    private Integer userId;
}
