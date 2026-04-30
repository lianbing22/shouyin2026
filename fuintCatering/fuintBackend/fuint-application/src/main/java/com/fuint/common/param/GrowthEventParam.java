package com.fuint.common.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class GrowthEventParam implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer merchantId;

    private Integer storeId;

    private Integer activityId;

    private Integer channelId;

    private String channelCode;

    private Integer userId;

    private Integer orderId;

    private String orderSn;

    @ApiModelProperty("事件类型")
    private String eventType;

    @ApiModelProperty("事件唯一键")
    private String eventKey;

    @ApiModelProperty("事件JSON")
    private String eventJson;

    @ApiModelProperty("事件时间")
    private Date eventTime;
}
