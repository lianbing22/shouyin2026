package com.fuint.common.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class GrowthChannelPageParam extends PageParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("活动ID")
    private Integer activityId;

    @ApiModelProperty("渠道编码")
    private String code;

    @ApiModelProperty("渠道名称")
    private String name;

    @ApiModelProperty("渠道类型")
    private String type;

    @ApiModelProperty("状态")
    private String status;
}
