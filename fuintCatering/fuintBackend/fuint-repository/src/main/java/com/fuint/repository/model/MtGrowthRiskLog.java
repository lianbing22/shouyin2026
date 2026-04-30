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
@TableName("mt_growth_risk_log")
@ApiModel(value = "MtGrowthRiskLog对象", description = "增长风控日志表")
public class MtGrowthRiskLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增ID")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    private Integer merchantId;

    private Integer storeId;

    private Integer activityId;

    private Integer channelId;

    private Long eventId;

    private Integer userId;

    private Integer orderId;

    private String riskType;

    private String riskLevel;

    private String status;

    private String reason;

    private String riskJson;

    private Date createTime;

    private Date updateTime;
}
