package com.fuint.common.service;

import com.fuint.common.dto.growth.GrowthAttributionDto;
import com.fuint.common.dto.growth.GrowthEventDto;
import com.fuint.common.dto.order.UserOrderDto;
import com.fuint.repository.model.MtOrder;

import java.math.BigDecimal;

/**
 * 增长风控服务。
 */
public interface GrowthRiskService {

    boolean allowAttribution(GrowthAttributionDto attribution);

    boolean allowTrack(GrowthEventDto event);

    boolean allowReward(UserOrderDto orderInfo);

    boolean allowReward(MtOrder orderInfo);

    boolean allowRewardWithRiskCheck(Integer userId, Integer merchantId, String clientIp, String deviceId, BigDecimal rewardValue);

    void logRisk(Integer merchantId, Integer storeId, Integer activityId, Integer channelId, Long eventId,
                 Integer userId, Integer orderId, String riskType, String riskLevel, String reason);
}
