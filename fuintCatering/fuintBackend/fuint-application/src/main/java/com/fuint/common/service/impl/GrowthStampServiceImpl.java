package com.fuint.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fuint.common.dto.growth.GrowthRewardConfigDto;
import com.fuint.common.dto.growth.GrowthRuleDto;
import com.fuint.common.dto.growth.GrowthStampDto;
import com.fuint.common.service.GrowthRewardService;
import com.fuint.common.service.GrowthRuleEngine;
import com.fuint.common.service.GrowthStampService;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.repository.mapper.MtGrowthUserStampLogMapper;
import com.fuint.repository.mapper.MtGrowthUserStampMapper;
import com.fuint.repository.model.MtGrowthActivity;
import com.fuint.repository.model.MtGrowthUserStamp;
import com.fuint.repository.model.MtGrowthUserStampLog;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor(onConstructor_ = {@Lazy})
public class GrowthStampServiceImpl implements GrowthStampService {

    private static final Logger logger = LoggerFactory.getLogger(GrowthStampServiceImpl.class);

    private MtGrowthUserStampMapper mtGrowthUserStampMapper;
    private MtGrowthUserStampLogMapper mtGrowthUserStampLogMapper;
    private GrowthRuleEngine growthRuleEngine;
    private GrowthRewardService growthRewardService;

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

        // 获取活动奖励配置
        GrowthRewardConfigDto rewardConfig = growthRuleEngine.getRewardConfig(matched);
        GrowthRewardConfigDto.RewardItem completionReward = rewardConfig.getCompletionReward();
        if (completionReward == null) {
            throw new BusinessCheckException("活动未配置完成奖励");
        }

        // 扣减印章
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

        // 发放完成奖励
        try {
            growthRewardService.grantStampCompletionReward(matched.getId(), userId, merchantId, storeId, completionReward);
        } catch (Exception e) {
            logger.error("集章卡兑换奖励发放失败, userId={}, activityId={}", userId, activityId, e);
            throw new BusinessCheckException("奖励发放失败：" + e.getMessage());
        }

        return true;
    }

    private MtGrowthUserStamp findOrCreate(Integer userId, Integer activityId, Integer merchantId, Integer storeId) {
        LambdaQueryWrapper<MtGrowthUserStamp> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthUserStamp::getUserId, userId);
        wrapper.eq(MtGrowthUserStamp::getActivityId, activityId);
        MtGrowthUserStamp stamp = mtGrowthUserStampMapper.selectOne(wrapper);
        if (stamp == null) {
            // 首次获得印章，新建记录并计算有效期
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

            // 计算 expireTime
            List<MtGrowthActivity> activities = growthRuleEngine.matchActivities(merchantId, storeId, "STAMP", userId, null, null, null);
            for (MtGrowthActivity a : activities) {
                if (a.getId().equals(activityId)) {
                    GrowthRuleDto rule = growthRuleEngine.getRuleConfig(a);
                    if (rule.getValidDays() != null && rule.getValidDays() > 0) {
                        Calendar cal = Calendar.getInstance();
                        cal.add(Calendar.DAY_OF_MONTH, rule.getValidDays());
                        // 截断到当天 23:59:59
                        cal.set(Calendar.HOUR_OF_DAY, 23);
                        cal.set(Calendar.MINUTE, 59);
                        cal.set(Calendar.SECOND, 59);
                        stamp.setExpireTime(cal.getTime());
                    }
                    break;
                }
            }

            mtGrowthUserStampMapper.insert(stamp);
        } else {
            // 后续获得印章时，检查是否已过期
            if (stamp.getExpireTime() != null && new Date().after(stamp.getExpireTime())) {
                // 已过期，重置印章数并重新计算有效期
                stamp.setCurrentStamps(0);
                stamp.setUpdateTime(new Date());

                List<MtGrowthActivity> activities = growthRuleEngine.matchActivities(merchantId, storeId, "STAMP", userId, null, null, null);
                for (MtGrowthActivity a : activities) {
                    if (a.getId().equals(activityId)) {
                        GrowthRuleDto rule = growthRuleEngine.getRuleConfig(a);
                        if (rule.getValidDays() != null && rule.getValidDays() > 0) {
                            Calendar cal = Calendar.getInstance();
                            cal.add(Calendar.DAY_OF_MONTH, rule.getValidDays());
                            cal.set(Calendar.HOUR_OF_DAY, 23);
                            cal.set(Calendar.MINUTE, 59);
                            cal.set(Calendar.SECOND, 59);
                            stamp.setExpireTime(cal.getTime());
                        } else {
                            stamp.setExpireTime(null);
                        }
                        break;
                    }
                }

                mtGrowthUserStampMapper.updateById(stamp);
            }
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
