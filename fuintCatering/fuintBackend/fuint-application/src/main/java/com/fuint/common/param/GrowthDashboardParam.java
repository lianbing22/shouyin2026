package com.fuint.common.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
public class GrowthDashboardParam extends PageParam {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("活动ID")
    private Integer activityId;

    @ApiModelProperty("开始时间")
    private Date beginTime;

    @ApiModelProperty("结束时间")
    private Date endTime;
}
