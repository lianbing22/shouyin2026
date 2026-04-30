package com.fuint.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fuint.common.dto.growth.GrowthRuleDto;
import com.fuint.common.dto.growth.GrowthStampDto;
import com.fuint.common.service.GrowthRuleEngine;
import com.fuint.common.service.GrowthStampService;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.repository.mapper.MtGrowthUserStampLogMapper;
import com.fuint.repository.mapper.MtGrowthUserStampMapper;
import com.fuint.repository.model.MtGrowthActivity;
import com.fuint.repository.model.MtGrowthUserStamp;
import com.fuint.repository.model.MtGrowthUserStampLog;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor(onConstructor_ = {@Lazy})
public class GrowthStampServiceImpl implements GrowthStampService {

    private MtGrowthUserStampMapper mtGrowthUserStampMapper;
    private MtGrowthUserStampLogMapper mtGrowthUserStampLogMapper;
    private GrowthRuleEngine growthRuleEngine;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GrowthStampDto awardStamps(Integer userId, Integer activityId, Integer orderId, String orderSn,
                                       Integer merchantId, Integer storeId, BigDecimal orderAmount) throws BusinessCheckException {
        MtGrowthUserStamp stamp = findOrCreate(userId, activityId, merchantId, storeId);

        List<MtGrowthActivity> activities = growthRuleEngine.matchActivities(merchantId, storeId, "STAMP", userId, null, null, orderAmount);
        MtGrowthActivity matched = null;
        for (MtGrowthActivity a : activities) {
            if (a.getId().equals(activityId)) {
                matched = a;
                break;
            }
        }
        if (matched == null) {
            return toDto(stamp, 0);
        }

        GrowthRuleDto rule = growthRuleEngine.getRuleConfig(matched);
        int stampsPerOrder = rule.getStampsPerOrder() != null ? rule.getStampsPerOrder() : 1;
        int totalRequired = rule.getTotalStampsRequired() != null ? rule.getTotalStampsRequired() : 8;

        stamp.setCurrentStamps(stamp.getCurrentStamps() + stampsPerOrder);
        stamp.setTotalEarned(stamp.getTotalEarned() + stampsPerOrder);
        stamp.setLastStampTime(new Date());
        stamp.setUpdateTime(new Date());
        mtGrowthUserStampMapper.updateById(stamp);

        MtGrowthUserStampLog log = new MtGrowthUserStampLog();
        log.setMerchantId(merchantId);
        log.setStoreId(storeId);
        log.setUserId(userId);
        log.setActivityId(activityId);
        log.setOrderId(orderId != null ? orderId : 0);
        log.setOrderSn(orderSn);
        log.setAction("EARN");
        log.setStampsChange(stampsPerOrder);
        log.setRemainStamps(stamp.getCurrentStamps());
        log.setCreateTime(new Date());
        mtGrowthUserStampLogMapper.insert(log);

        return toDto(stamp, totalRequired);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void awardStampsAfterPayment(Integer userId, Integer orderId, String orderSn,
                                        Integer merchantId, Integer storeId, BigDecimal orderAmount) throws BusinessCheckException {
        if (userId == null || merchantId == null) {
            return;
        }
        List<MtGrowthActivity> activities = growthRuleEngine.matchActivities(merchantId, storeId, "PAY", userId, null, null, orderAmount);
        for (MtGrowthActivity activity : activities) {
            if ("STAMP".equals(activity.getType())) {
                awardStamps(userId, activity.getId(), orderId, orderSn, merchantId, storeId, orderAmount);
            }
        }
    }

    @Override
    public GrowthStampDto getUserStamp(Integer userId, Integer activityId) {
        if (userId == null || activityId == null) {
            return null;
        }
        LambdaQueryWrapper<MtGrowthUserStamp> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthUserStamp::getUserId, userId);
        wrapper.eq(MtGrowthUserStamp::getActivityId, activityId);
        MtGrowthUserStamp stamp = mtGrowthUserStampMapper.selectOne(wrapper);
        if (stamp == null) {
            return null;
        }
        List<MtGrowthActivity> activities = growthRuleEngine.matchActivities(stamp.getMerchantId(), stamp.getStoreId(), "STAMP", userId, null, null, null);
        int totalRequired = 8;
        for (MtGrowthActivity a : activities) {
            if (a.getId().equals(activityId)) {
                GrowthRuleDto rule = growthRuleEngine.getRuleConfig(a);
                totalRequired = rule.getTotalStampsRequired() != null ? rule.getTotalStampsRequired() : 8;
                break;
            }
        }
        return toDto(stamp, totalRequired);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean redeemStamp(Integer userId, Integer activityId, Integer merchantId, Integer storeId) throws BusinessCheckException {
        LambdaQueryWrapper<MtGrowthUserStamp> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthUserStamp::getUserId, userId);
        wrapper.eq(MtGrowthUserStamp::getActivityId, activityId);
        MtGrowthUserStamp stamp = mtGrowthUserStampMapper.selectOne(wrapper);
        if (stamp == null) {
            throw new BusinessCheckException("集章卡不存在");
        }

        List<MtGrowthActivity> activities = growthRuleEngine.matchActivities(merchantId, storeId, "STAMP", userId, null, null, null);
        MtGrowthActivity matched = null;
        for (MtGrowthActivity a : activities) {
            if (a.getId().equals(activityId)) {
                matched = a;
                break;
            }
        }
        if (matched == null) {
            throw new BusinessCheckException("活动不存在或已结束");
        }

        GrowthRuleDto rule = growthRuleEngine.getRuleConfig(matched);
        int totalRequired = rule.getTotalStampsRequired() != null ? rule.getTotalStampsRequired() : 8;
        if (stamp.getCurrentStamps() < totalRequired) {
            throw new BusinessCheckException("集章不足，还差" + (totalRequired - stamp.getCurrentStamps()) + "杯");
        }

        stamp.setCurrentStamps(stamp.getCurrentStamps() - totalRequired);
        stamp.setTotalRedeemed(stamp.getTotalRedeemed() + 1);
        stamp.setUpdateTime(new Date());
        mtGrowthUserStampMapper.updateById(stamp);

        MtGrowthUserStampLog log = new MtGrowthUserStampLog();
        log.setMerchantId(merchantId);
        log.setStoreId(storeId);
        log.setUserId(userId);
        log.setActivityId(activityId);
        log.setAction("REDEEM");
        log.setStampsChange(-totalRequired);
        log.setRemainStamps(stamp.getCurrentStamps());
        log.setCreateTime(new Date());
        mtGrowthUserStampLogMapper.insert(log);

        return true;
    }

    private MtGrowthUserStamp findOrCreate(Integer userId, Integer activityId, Integer merchantId, Integer storeId) {
        LambdaQueryWrapper<MtGrowthUserStamp> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthUserStamp::getUserId, userId);
        wrapper.eq(MtGrowthUserStamp::getActivityId, activityId);
        MtGrowthUserStamp stamp = mtGrowthUserStampMapper.selectOne(wrapper);
        if (stamp == null) {
            stamp = new MtGrowthUserStamp();
            stamp.setMerchantId(merchantId);
            stamp.setStoreId(storeId);
            stamp.setUserId(userId);
            stamp.setActivityId(activityId);
            stamp.setCurrentStamps(0);
            stamp.setTotalEarned(0);
            stamp.setTotalRedeemed(0);
            stamp.setStatus("A");
            stamp.setCreateTime(new Date());
            stamp.setUpdateTime(new Date());
            mtGrowthUserStampMapper.insert(stamp);
        }
        return stamp;
    }

    private GrowthStampDto toDto(MtGrowthUserStamp stamp, int totalRequired) {
        GrowthStampDto dto = new GrowthStampDto();
        dto.setUserId(stamp.getUserId());
        dto.setActivityId(stamp.getActivityId());
        dto.setCurrentStamps(stamp.getCurrentStamps());
        dto.setTotalEarned(stamp.getTotalEarned());
        dto.setTotalRedeemed(stamp.getTotalRedeemed());
        dto.setTotalRequired(totalRequired);
        dto.setLastStampTime(stamp.getLastStampTime());
        dto.setExpireTime(stamp.getExpireTime());
        return dto;
    }
}
