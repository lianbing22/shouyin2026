package com.fuint.common.service;

import com.fuint.common.dto.growth.GrowthRewardConfigDto;
import com.fuint.common.dto.growth.GrowthRuleDto;
import com.fuint.repository.model.MtGrowthActivity;

import java.math.BigDecimal;
import java.util.List;

public interface GrowthRuleEngine {

    List<MtGrowthActivity> matchActivities(Integer merchantId, Integer storeId,
                                            String eventType, Integer userId,
                                            Integer categoryId, String memberTier,
                                            BigDecimal orderAmount);

    boolean evaluateRule(MtGrowthActivity activity, String eventType, Integer userId,
                        Integer storeId, BigDecimal orderAmount, String memberTier,
                        Integer categoryId, Integer invitorUserId);

    GrowthRewardConfigDto getRewardConfig(MtGrowthActivity activity);

    GrowthRuleDto getRuleConfig(MtGrowthActivity activity);
}
