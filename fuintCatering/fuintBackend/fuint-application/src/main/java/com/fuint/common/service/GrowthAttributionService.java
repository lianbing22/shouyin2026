package com.fuint.common.service;

import com.fuint.common.dto.growth.GrowthAttributionDto;
import com.fuint.common.dto.growth.GrowthEventDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 增长归因与埋点服务。
 */
public interface GrowthAttributionService {

    GrowthAttributionDto parseAttribution(HttpServletRequest request);

    GrowthAttributionDto parseAttribution(Integer merchantId, Integer storeId, Integer userId, String openId, String shareId, Object source);

    GrowthAttributionDto saveAttribution(GrowthAttributionDto attribution);

    GrowthEventDto track(GrowthEventDto event);

    List<GrowthEventDto> recentEvents(Integer userId);

    GrowthAttributionDto getAttribution(Integer userId);

    boolean isNewUser(Integer userId, Integer merchantId);
}
