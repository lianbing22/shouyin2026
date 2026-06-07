package com.fuint.repository.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("mt_growth_reward")
@ApiModel(value = "MtGrowthReward对象", description = "增长奖励表")
public class MtGrowthReward implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增ID")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    private Integer merchantId;

    private Integer storeId;

    private Integer activityId;

    private Integer channelId;

    private String channelCode;

    private Long eventId;

    private Integer userId;

    @ApiModelProperty("邀请人用户ID")
    private Integer invitorUserId;

    @ApiModelProperty("奖励目标类型 SELF/INVITOR/INVITEE")
    private String targetType;

    private Integer orderId;

    private String orderSn;

    private BigDecimal orderAmount;

    private String rewardType;

    private String rewardStatus;

    private String rewardJson;

    private BigDecimal amount;

    private Integer point;

    private Integer couponId;

    private String failReason;

    private String auditReason;

    private Date grantTime;

    private Integer retryCount;

    private Date createTime;

    private Date updateTime;
}
