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
@TableName("mt_growth_user_stamp_log")
@ApiModel(value = "MtGrowthUserStampLog对象", description = "集章日志表")
public class MtGrowthUserStampLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增ID")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("所属商户ID")
    private Integer merchantId;

    @ApiModelProperty("所属店铺ID")
    private Integer storeId;

    @ApiModelProperty("用户ID")
    private Integer userId;

    @ApiModelProperty("活动ID")
    private Integer activityId;

    @ApiModelProperty("订单ID")
    private Integer orderId;

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty("动作 EARN/REDEEM")
    private String action;

    @ApiModelProperty("章数变化")
    private Integer stampsChange;

    @ApiModelProperty("剩余章数")
    private Integer remainStamps;

    @ApiModelProperty("创建时间")
    private Date createTime;
}
