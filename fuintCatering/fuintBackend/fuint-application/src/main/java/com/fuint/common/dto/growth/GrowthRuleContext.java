package com.fuint.common.dto.growth;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class GrowthRuleContext implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("商户ID")
    private Integer merchantId;

    @ApiModelProperty("店铺ID")
    private Integer storeId;

    @ApiModelProperty("用户ID")
    private Integer userId;

    @ApiModelProperty("邀请人用户ID")
    private Integer invitorUserId;

    @ApiModelProperty("事件类型")
    private String eventType;

    @ApiModelProperty("订单金额")
    private BigDecimal orderAmount;

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty("订单ID")
    private Integer orderId;

    @ApiModelProperty("商品分类ID")
    private Integer categoryId;

    @ApiModelProperty("会员等级")
    private String memberTier;

    @ApiModelProperty("活动ID")
    private Integer activityId;

    @ApiModelProperty("渠道编码")
    private String channelCode;

    @ApiModelProperty("分享ID")
    private String shareId;

    @ApiModelProperty("客户端IP")
    private String clientIp;

    @ApiModelProperty("设备ID")
    private String deviceId;
}
