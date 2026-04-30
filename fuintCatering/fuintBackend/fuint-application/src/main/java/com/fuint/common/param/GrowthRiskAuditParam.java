package com.fuint.common.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class GrowthRiskAuditParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("奖励ID")
    private Long rewardId;

    @ApiModelProperty("审核动作 APPROVE/REJECT")
    private String action;

    @ApiModelProperty("审核原因")
    private String reason;
}
