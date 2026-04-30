package com.fuint.common.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class GrowthActivityPageParam extends PageParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("活动名称")
    private String name;

    @ApiModelProperty("活动类型")
    private String type;

    @ApiModelProperty("状态")
    private String status;
}
