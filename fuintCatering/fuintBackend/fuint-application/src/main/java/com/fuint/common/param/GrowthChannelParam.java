package com.fuint.common.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class GrowthChannelParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("渠道ID")
    private Integer id;

    @ApiModelProperty("所属商户ID")
    private Integer merchantId;

    @ApiModelProperty("所属店铺ID")
    private Integer storeId;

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

    @ApiModelProperty("规则JSON")
    private String ruleJson;

    @ApiModelProperty("扩展JSON")
    private String extJson;

    @ApiModelProperty("最后操作人")
    private String operator;
}
