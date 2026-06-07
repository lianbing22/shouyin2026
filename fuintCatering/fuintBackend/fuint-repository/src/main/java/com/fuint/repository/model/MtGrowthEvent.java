package com.fuint.repository.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("mt_growth_event")
@ApiModel(value = "MtGrowthEvent对象", description = "增长事件表")
public class MtGrowthEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增ID")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("所属商户ID")
    private Integer merchantId;

    @ApiModelProperty("所属店铺ID")
    private Integer storeId;

    @ApiModelProperty("活动ID")
    private Integer activityId;

    @ApiModelProperty("渠道ID")
    private Integer channelId;

    @ApiModelProperty("渠道编码")
    private String channelCode;

    @ApiModelProperty("用户ID")
    private Integer userId;

    @ApiModelProperty("订单ID")
    private Integer orderId;

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty("事件类型")
    private String eventType;

    @ApiModelProperty("事件唯一键")
    private String eventKey;

    @ApiModelProperty("事件JSON")
    private String eventJson;

    @ApiModelProperty("事件时间")
    private Date eventTime;

    @ApiModelProperty("客户端IP")
    private String clientIp;

    @ApiModelProperty("设备ID")
    private String deviceId;

    @ApiModelProperty("创建时间")
    private Date createTime;
}
