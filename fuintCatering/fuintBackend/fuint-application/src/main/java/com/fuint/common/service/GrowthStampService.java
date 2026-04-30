package com.fuint.common.service;

import com.fuint.common.dto.growth.GrowthStampDto;
import com.fuint.framework.exception.BusinessCheckException;

import java.math.BigDecimal;

public interface GrowthStampService {

    GrowthStampDto awardStamps(Integer userId, Integer activityId, Integer orderId, String orderSn,
                               Integer merchantId, Integer storeId, BigDecimal orderAmount) throws BusinessCheckException;

    void awardStampsAfterPayment(Integer userId, Integer orderId, String orderSn,
                                 Integer merchantId, Integer storeId, BigDecimal orderAmount) throws BusinessCheckException;

    GrowthStampDto getUserStamp(Integer userId, Integer activityId);

    boolean redeemStamp(Integer userId, Integer activityId, Integer merchantId, Integer storeId) throws BusinessCheckException;
}
