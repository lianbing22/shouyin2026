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
@TableName("mt_growth_user_stamp")
@ApiModel(value = "MtGrowthUserStamp对象", description = "用户集章卡表")
public class MtGrowthUserStamp implements Serializable {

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

    @ApiModelProperty("当前章数")
    private Integer currentStamps;

    @ApiModelProperty("累计获得章数")
    private Integer totalEarned;

    @ApiModelProperty("累计兑换次数")
    private Integer totalRedeemed;

    @ApiModelProperty("最后盖章时间")
    private Date lastStampTime;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("过期时间")
    private Date expireTime;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新时间")
    private Date updateTime;
}
