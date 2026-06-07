package com.fuint.common.service;

import com.fuint.common.dto.growth.GrowthRewardConfigDto;
import com.fuint.common.dto.growth.GrowthRewardDto;
import com.fuint.common.dto.order.UserOrderDto;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.repository.model.MtGrowthReward;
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

    /**
     * 发放集章卡完成奖励
     */
    void grantStampCompletionReward(Integer activityId, Integer userId, Integer merchantId, Integer storeId,
                                    GrowthRewardConfigDto.RewardItem rewardItem) throws BusinessCheckException;

    /**
     * 注册后发放新人奖励
     */
    GrowthRewardDto rewardAfterRegister(Integer userId, Integer merchantId, Integer storeId,
                                        Integer channelId, String channelCode) throws BusinessCheckException;

    /**
     * 重试发放失败的奖励
     */
    void retryFailedReward(MtGrowthReward reward);
}
