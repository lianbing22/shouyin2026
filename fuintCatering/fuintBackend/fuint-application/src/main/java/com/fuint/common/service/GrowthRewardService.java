package com.fuint.common.service;

import com.fuint.common.dto.growth.GrowthRewardDto;
import com.fuint.common.dto.growth.GrowthStampDto;
import com.fuint.common.dto.order.UserOrderDto;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.repository.model.MtOrder;

import java.util.List;

public interface GrowthRewardService {

    GrowthRewardDto rewardAfterPayment(UserOrderDto orderInfo) throws BusinessCheckException;

    GrowthRewardDto rewardAfterPayment(MtOrder orderInfo) throws BusinessCheckException;

    GrowthRewardDto revokeByRefund(Integer refundId, Integer orderId, String orderSn);

    List<GrowthRewardDto> rewardList(Integer userId);

    GrowthRewardDto rewardAfterShare(Integer userId, Integer merchantId, Integer storeId, Integer activityId, String channelCode, String spm, String shareId) throws BusinessCheckException;

    List<GrowthRewardDto> receiveReward(Integer userId, Integer merchantId, Integer storeId, Integer activityId,
                                        String eventType, String channelCode, String spm, String shareId) throws BusinessCheckException;

    GrowthStampDto getStampCard(Integer userId, Integer activityId);
}
