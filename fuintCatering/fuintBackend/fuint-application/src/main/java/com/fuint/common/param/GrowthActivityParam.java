package com.fuint.common.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class GrowthActivityParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("活动ID")
    private Integer id;

    @ApiModelProperty("所属商户ID")
    private Integer merchantId;

    @ApiModelProperty("所属店铺ID")
    private Integer storeId;

    @ApiModelProperty("活动名称")
    private String name;

    @ApiModelProperty("活动类型")
    private String type;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("规则JSON")
    private String ruleJson;

    @ApiModelProperty("奖励JSON")
    private String rewardJson;

    @ApiModelProperty("开始时间")
    private Date startTime;

    @ApiModelProperty("结束时间")
    private Date endTime;

    @ApiModelProperty("活动说明")
    private String description;

    @ApiModelProperty("最后操作人")
    private String operator;
}
