package com.fuint.common.dto.growth;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * 增长事件埋点。
 */
@Data
public class GrowthEventDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String eventType;

    private String eventCode;

    private String activityId;

    private String channelCode;

    private String spm;

    private String scene;

    private String shareId;

    private Integer merchantId;

    private Integer storeId;

    private Integer userId;

    private Integer orderId;

    private String orderSn;

    private Map<String, Object> extra;

    private Date createTime;
}
