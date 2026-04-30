package com.fuint.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fuint.common.dto.growth.GrowthAttributionDto;
import com.fuint.common.dto.growth.GrowthEventDto;
import com.fuint.common.dto.order.UserOrderDto;
import com.fuint.common.enums.GrowthRewardStatusEnum;
import com.fuint.common.service.GrowthRiskService;
import com.fuint.repository.mapper.MtGrowthEventMapper;
import com.fuint.repository.mapper.MtGrowthRewardMapper;
import com.fuint.repository.mapper.MtGrowthRiskLogMapper;
import com.fuint.repository.model.MtGrowthEvent;
import com.fuint.repository.model.MtGrowthReward;
import com.fuint.repository.model.MtGrowthRiskLog;
import com.fuint.repository.model.MtOrder;
import com.fuint.utils.StringUtil;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;

@Service
@AllArgsConstructor(onConstructor_ = {@Lazy})
public class GrowthRiskServiceImpl implements GrowthRiskService {

    private MtGrowthRiskLogMapper riskLogMapper;
    private MtGrowthRewardMapper rewardMapper;
    private MtGrowthEventMapper eventMapper;

    private static final int MAX_DAILY_REWARDS = 50;

    @Override
    public boolean allowAttribution(GrowthAttributionDto attribution) {
        if (attribution == null || attribution.getUserId() == null) {
            return false;
        }
        return hasAnyGrowthParam(attribution);
    }

    @Override
    public boolean allowTrack(GrowthEventDto event) {
        return event != null && (StringUtil.isNotEmpty(event.getEventType()) || StringUtil.isNotEmpty(event.getEventCode()));
    }

    @Override
    public boolean allowReward(UserOrderDto orderInfo) {
        if (orderInfo == null || orderInfo.getUserId() == null || orderInfo.getId() == null) {
            return false;
        }
        return checkRewardRules(orderInfo.getUserId(), orderInfo.getId());
    }

    @Override
    public boolean allowReward(MtOrder orderInfo) {
        if (orderInfo == null || orderInfo.getUserId() == null || orderInfo.getId() == null) {
            return false;
        }
        return checkRewardRules(orderInfo.getUserId(), orderInfo.getId());
    }

    private boolean checkRewardRules(Integer userId, Integer orderId) {
        LambdaQueryWrapper<MtGrowthReward> dupWrapper = Wrappers.lambdaQuery();
        dupWrapper.eq(MtGrowthReward::getOrderId, orderId);
        dupWrapper.ne(MtGrowthReward::getRewardStatus, GrowthRewardStatusEnum.CANCELED.getKey());
        dupWrapper.ne(MtGrowthReward::getRewardStatus, GrowthRewardStatusEnum.REVOKED.getKey());
        long existing = rewardMapper.selectCount(dupWrapper);
        if (existing > 0) {
            logRisk(null, null, 0, 0, 0L, userId, orderId, "DUPLICATE_REWARD", "HIGH", "订单已有奖励记录 orderId=" + orderId);
            return false;
        }

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date todayStart = cal.getTime();

        LambdaQueryWrapper<MtGrowthReward> dailyWrapper = Wrappers.lambdaQuery();
        dailyWrapper.eq(MtGrowthReward::getUserId, userId);
        dailyWrapper.ge(MtGrowthReward::getCreateTime, todayStart);
        long dailyCount = rewardMapper.selectCount(dailyWrapper);
        if (dailyCount >= MAX_DAILY_REWARDS) {
            logRisk(null, null, 0, 0, 0L, userId, orderId, "DAILY_LIMIT", "MEDIUM", "用户每日奖励上限 userId=" + userId);
            return false;
        }

        return true;
    }

    @Override
    public void logRisk(Integer merchantId, Integer storeId, Integer activityId, Integer channelId, Long eventId,
                        Integer userId, Integer orderId, String riskType, String riskLevel, String reason) {
        try {
            MtGrowthRiskLog risk = new MtGrowthRiskLog();
            risk.setMerchantId(merchantId != null ? merchantId : 0);
            risk.setStoreId(storeId != null ? storeId : 0);
            risk.setActivityId(activityId != null ? activityId : 0);
            risk.setChannelId(channelId != null ? channelId : 0);
            risk.setEventId(eventId != null ? eventId : 0L);
            risk.setUserId(userId != null ? userId : 0);
            risk.setOrderId(orderId != null ? orderId : 0);
            risk.setRiskType(riskType);
            risk.setRiskLevel(riskLevel);
            risk.setStatus("A");
            risk.setReason(reason);
            risk.setCreateTime(new Date());
            risk.setUpdateTime(new Date());
            riskLogMapper.insert(risk);
        } catch (Exception ignored) {
        }
    }

    private boolean hasAnyGrowthParam(GrowthAttributionDto attribution) {
        return StringUtil.isNotEmpty(attribution.getActivityId())
                || StringUtil.isNotEmpty(attribution.getChannelCode())
                || StringUtil.isNotEmpty(attribution.getSpm())
                || StringUtil.isNotEmpty(attribution.getScene())
                || StringUtil.isNotEmpty(attribution.getShareId());
    }
}
