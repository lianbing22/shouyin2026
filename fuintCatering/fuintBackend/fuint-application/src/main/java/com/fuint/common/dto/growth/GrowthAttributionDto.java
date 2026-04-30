package com.fuint.common.dto.growth;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 增长归因参数。
 */
@Data
public class GrowthAttributionDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String activityId;

    private String channelCode;

    private String spm;

    private String scene;

    private String shareId;

    private Integer merchantId;

    private Integer storeId;

    private Integer userId;

    private String openId;

    private Date createTime;
}
