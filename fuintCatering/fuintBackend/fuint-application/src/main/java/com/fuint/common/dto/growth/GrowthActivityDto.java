package com.fuint.common.dto.growth;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 客户端增长活动展示对象。
 */
@Data
public class GrowthActivityDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String activityId;

    private String name;

    private String channelCode;

    private String scene;

    private String status;

    private Integer rewardPoint;

    private Integer couponId;

    private Date beginTime;

    private Date endTime;
}
