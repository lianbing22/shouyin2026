package com.fuint.common.dto.growth;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 增长奖励发放记录。
 */
@Data
public class GrowthRewardDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String rewardNo;

    private String activityId;

    private Integer merchantId;

    private Integer storeId;

    private Integer userId;

    private Integer invitorUserId;

    private String targetType;

    private String channelCode;

    private Integer orderId;

    private String orderSn;

    private Integer pointAmount;

    private Integer couponId;

    private String status;

    private String remark;

    private String auditReason;

    private Date createTime;
}
