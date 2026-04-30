package com.fuint.common.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class GrowthQrCodeParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("商户ID")
    private Integer merchantId;

    @ApiModelProperty("店铺ID")
    private Integer storeId;

    @ApiModelProperty("活动ID")
    private Integer activityId;

    @ApiModelProperty("渠道ID")
    private Integer channelId;

    @ApiModelProperty("小程序页面")
    private String page;

    @ApiModelProperty("渠道类型 STORE/TABLE/COMMUNITY/STAFF/DEFAULT")
    private String channelType;

    @ApiModelProperty("二维码宽度")
    private Integer width;
}
