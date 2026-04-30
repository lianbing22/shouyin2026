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
@TableName("mt_growth_channel")
@ApiModel(value = "MtGrowthChannel对象", description = "增长渠道表")
public class MtGrowthChannel implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增ID")
    @TableId(value = "ID", type = IdType.AUTO)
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

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新时间")
    private Date updateTime;
}
