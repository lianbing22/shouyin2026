package com.fuint.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fuint.common.dto.system.AccountInfo;
import com.fuint.common.dto.growth.GrowthAttributionDto;
import com.fuint.common.dto.growth.GrowthEventDto;
import com.fuint.common.dto.growth.GrowthRewardConfigDto;
import com.fuint.common.dto.growth.GrowthRewardDto;
import com.fuint.common.dto.growth.GrowthRuleDto;
import com.fuint.common.dto.order.UserOrderDto;
import com.fuint.common.enums.GrowthRewardStatusEnum;
import com.fuint.common.enums.StatusEnum;
import com.fuint.common.service.CouponService;
import com.fuint.common.service.GrowthAttributionService;
import com.fuint.common.service.GrowthRuleEngine;
import com.fuint.common.service.GrowthRewardService;
import com.fuint.common.service.GrowthRiskService;
import com.fuint.common.service.PointService;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.repository.mapper.MtGrowthActivityMapper;
import com.fuint.repository.mapper.MtGrowthChannelMapper;
import com.fuint.repository.mapper.MtGrowthRewardMapper;
import com.fuint.repository.mapper.MtOrderGoodsMapper;
import com.fuint.repository.mapper.MtUserMapper;
import com.fuint.repository.model.MtGrowthActivity;
import com.fuint.repository.model.MtGrowthChannel;
import com.fuint.repository.model.MtGrowthReward;
import com.fuint.repository.model.MtOrder;
import com.fuint.repository.model.MtOrderGoods;
import com.fuint.repository.model.MtPoint;
import com.fuint.repository.model.MtUser;
import com.fuint.utils.StringUtil;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor(onConstructor_ = {@Lazy})
public class GrowthRewardServiceImpl implements GrowthRewardService {

    private static final Logger logger = LoggerFactory.getLogger(GrowthRewardServiceImpl.class);

    private PointService pointService;
    private CouponService couponService;
    private GrowthRiskService growthRiskService;
    private GrowthAttributionService growthAttributionService;
    private GrowthRuleEngine growthRuleEngine;
    private MtGrowthRewardMapper mtGrowthRewardMapper;
    private MtGrowthChannelMapper mtGrowthChannelMapper;
    private MtGrowthActivityMapper mtGrowthActivityMapper;
    private MtUserMapper mtUserMapper;
    private MtOrderGoodsMapper mtOrderGoodsMapper;

    @Override
    public GrowthRewardDto rewardAfterPayment(com.fuint.common.dto.order.UserOrderDto orderInfo) throws BusinessCheckException {
        if (!growthRiskService.allowReward(orderInfo)) {
            return null;
        }
        return processPaymentRewards(orderInfo.getMerchantId(), orderInfo.getStoreId(),
                orderInfo.getUserId(), orderInfo.getId(), orderInfo.getOrderSn(),
                orderInfo.getPayAmount() != null ? orderInfo.getPayAmount() : BigDecimal.ZERO);
    }

    @Override
    public GrowthRewardDto rewardAfterPayment(MtOrder orderInfo) throws BusinessCheckException {
        if (!growthRiskService.allowReward(orderInfo)) {
            return null;
        }
        BigDecimal amount = orderInfo.getAmount() != null ? orderInfo.getAmount() : BigDecimal.ZERO;
        return processPaymentRewards(orderInfo.getMerchantId(), orderInfo.getStoreId(),
                orderInfo.getUserId(), orderInfo.getId(), orderInfo.getOrderSn(), amount);
    }

    @Override
    public GrowthRewardDto revokeByRefund(Integer refundId, Integer orderId, String orderSn) {
        LambdaQueryWrapper<MtGrowthReward> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthReward::getOrderId, orderId);
        wrapper.ne(MtGrowthReward::getRewardStatus, GrowthRewardStatusEnum.CANCELED.getKey());
        wrapper.ne(MtGrowthReward::getRewardStatus, GrowthRewardStatusEnum.REVOKED.getKey());
        List<MtGrowthReward> rewards = mtGrowthRewardMapper.selectList(wrapper);
        for (MtGrowthReward reward : rewards) {
            revokeRewardAsset(reward, refundId);
            reward.setRewardStatus(GrowthRewardStatusEnum.REVOKED.getKey());
            reward.setFailReason("退款撤销，refundId=" + refundId);
            reward.setUpdateTime(new Date());
            mtGrowthRewardMapper.updateById(reward);
        }
        GrowthRewardDto dto = new GrowthRewardDto();
        dto.setStatus("REVOKED");
        dto.setOrderId(orderId);
        dto.setOrderSn(orderSn);
        dto.setRemark("退款奖励撤销，refundId=" + refundId);
        return dto;
    }

    @Override
    public List<GrowthRewardDto> rewardList(Integer userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<MtGrowthReward> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthReward::getUserId, userId);
        wrapper.orderByDesc(MtGrowthReward::getId);
        List<MtGrowthReward> rewards = mtGrowthRewardMapper.selectList(wrapper);
        return rewards.stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public GrowthRewardDto rewardAfterShare(Integer userId, Integer merchantId, Integer storeId, Integer activityId, String channelCode, String spm, String shareId) throws BusinessCheckException {
        List<GrowthRewardDto> rewards = receiveReward(userId, merchantId, storeId, activityId, "SHARE", channelCode, spm, shareId);
        return rewards.isEmpty() ? null : rewards.get(0);
    }

    @Override
    public List<GrowthRewardDto> receiveReward(Integer userId, Integer merchantId, Integer storeId, Integer activityId,
                                               String eventType, String channelCode, String spm, String shareId) throws BusinessCheckException {
        List<GrowthRewardDto> result = new ArrayList<>();
        if (userId == null || userId <= 0) {
            throw new BusinessCheckException("请先登录");
        }
        if (merchantId == null || merchantId <= 0) {
            throw new BusinessCheckException("所属商户不能为空");
        }
        String trigger = StringUtil.isEmpty(eventType) ? "SHARE" : eventType.toUpperCase();
        Integer invitorUserId = parseUserId(shareId);
        if (invitorUserId != null && invitorUserId.equals(userId)) {
            growthRiskService.logRisk(merchantId, storeId, activityId, 0, 0L, userId, 0, "SELF_INVITE", "HIGH", "用户不能领取自己的邀请奖励");
            throw new BusinessCheckException("不能领取自己的邀请奖励");
        }

        List<MtGrowthActivity> activities = growthRuleEngine.matchActivities(merchantId, storeId, trigger, userId, null, null, null);
        MtGrowthActivity matched = null;
        for (MtGrowthActivity a : activities) {
            if (activityId != null && activityId > 0 && activityId.equals(a.getId())) {
                matched = a;
                break;
            }
        }
        if (matched == null && !activities.isEmpty()) {
            matched = activities.get(0);
        }
        if (matched == null) {
            return result;
        }
        if (hasReceived(userId, matched.getId(), trigger)) {
            growthRiskService.logRisk(merchantId, storeId, matched.getId(), 0, 0L, userId, 0, "DUPLICATE_RECEIVE", "MEDIUM", "用户重复领取活动奖励");
            return result;
        }
        GrowthRewardConfigDto config = growthRuleEngine.getRewardConfig(matched);
        GrowthRewardConfigDto.RewardItem rewardItem = resolveReceiveRewardItem(config);
        if (rewardItem == null) {
            return result;
        }
        MtGrowthChannel channel = resolveChannel(matched.getMerchantId(), storeId, channelCode);
        GrowthRewardDto reward = grantReward(matched.getId(), userId, invitorUserId, trigger, 0, null,
                BigDecimal.ZERO, rewardItem, matched.getMerchantId(), storeId, channel, channelCode);
        result.add(reward);

        GrowthEventDto event = new GrowthEventDto();
        event.setEventType("receive");
        event.setActivityId(String.valueOf(matched.getId()));
        event.setMerchantId(matched.getMerchantId());
        event.setStoreId(storeId);
        event.setUserId(userId);
        event.setChannelCode(channelCode);
        event.setSpm(spm);
        event.setShareId(shareId);
        Map<String, Object> extra = new HashMap<>();
        extra.put("trigger", trigger);
        extra.put("rewardNo", reward.getRewardNo());
        event.setExtra(extra);
        growthAttributionService.track(event);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantStampCompletionReward(Integer activityId, Integer userId, Integer merchantId, Integer storeId,
                                           GrowthRewardConfigDto.RewardItem rewardItem) throws BusinessCheckException {
        if (rewardItem == null) {
            throw new BusinessCheckException("奖励配置为空");
        }

        // 检查是否已发放过（防止重复）
        MtGrowthReward existingReward = findReceivedForOrder(userId, activityId, "STAMP_COMPLETE", 0);
        if (existingReward != null) {
            logger.info("集章卡完成奖励已发放过, userId={}, activityId={}", userId, activityId);
            return;
        }

        // 创建奖励记录
        MtGrowthReward reward = new MtGrowthReward();
        reward.setMerchantId(merchantId);
        reward.setStoreId(storeId);
        reward.setActivityId(activityId);
        reward.setChannelId(0);
        reward.setChannelCode(null);
        reward.setEventId(0L);
        reward.setUserId(userId);
        reward.setInvitorUserId(0);
        reward.setTargetType("STAMP_COMPLETE");
        reward.setOrderId(0);
        reward.setOrderSn(null);
        reward.setOrderAmount(BigDecimal.ZERO);
        reward.setRewardType(rewardItem.getType() != null ? rewardItem.getType() : "POINT");
        reward.setRewardStatus(GrowthRewardStatusEnum.GRANTED.getKey());
        reward.setPoint(rewardItem.getPoint() != null ? rewardItem.getPoint() : 0);
        reward.setCouponId(rewardItem.getCouponId() != null ? rewardItem.getCouponId() : 0);
        reward.setAmount(rewardItem.getAmount() != null ? rewardItem.getAmount() : BigDecimal.ZERO);
        reward.setRewardJson("{\"description\":\"" + (rewardItem.getDescription() != null ? rewardItem.getDescription() : "集章完成奖励") + "\"}");
        reward.setGrantTime(new Date());
        reward.setCreateTime(new Date());
        reward.setUpdateTime(new Date());
        mtGrowthRewardMapper.insert(reward);

        // 发放实际资产
        if ("POINT".equals(rewardItem.getType()) && rewardItem.getPoint() != null && rewardItem.getPoint() > 0) {
            MtPoint point = new MtPoint();
            point.setUserId(userId);
            point.setStoreId(storeId);
            point.setMerchantId(merchantId);
            point.setOrderSn(null);
            point.setAmount(rewardItem.getPoint());
            point.setDescription("集章卡完成奖励");
            point.setOperator("growth");
            pointService.addPoint(point);
        }
        if ("COUPON".equals(rewardItem.getType()) && rewardItem.getCouponId() != null && rewardItem.getCouponId() > 0) {
            couponService.sendCoupon(rewardItem.getCouponId(), userId, 1, true, "GR" + reward.getId(), buildGrowthAccount(merchantId, storeId));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GrowthRewardDto rewardAfterRegister(Integer userId, Integer merchantId, Integer storeId,
                                               Integer channelId, String channelCode) throws BusinessCheckException {
        if (userId == null || userId <= 0) {
            return null;
        }

        // 查找匹配的 REGISTER 类型活动
        LambdaQueryWrapper<MtGrowthActivity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthActivity::getStatus, StatusEnum.ENABLED.getKey());
        wrapper.eq(MtGrowthActivity::getMerchantId, merchantId);
        wrapper.eq(MtGrowthActivity::getType, "REGISTER");
        wrapper.le(MtGrowthActivity::getStartTime, new Date());
        wrapper.ge(MtGrowthActivity::getEndTime, new Date());
        List<MtGrowthActivity> activities = mtGrowthActivityMapper.selectList(wrapper);

        GrowthRewardDto result = null;
        for (MtGrowthActivity activity : activities) {
            GrowthRewardConfigDto config = growthRuleEngine.getRewardConfig(activity);
            if (config.getInviteeReward() == null) {
                continue;
            }

            // 检查是否已领取过
            if (hasReceived(userId, activity.getId(), "INVITEE")) {
                continue;
            }

            MtGrowthChannel channel = resolveChannel(merchantId, storeId, channelCode);
            result = grantReward(activity.getId(), userId, null, "INVITEE", null, null,
                    BigDecimal.ZERO, config.getInviteeReward(), merchantId, storeId, channel, channelCode);

            // 记录事件
            GrowthEventDto event = new GrowthEventDto();
            event.setEventType("register_reward");
            event.setActivityId(String.valueOf(activity.getId()));
            event.setMerchantId(merchantId);
            event.setStoreId(storeId);
            event.setUserId(userId);
            event.setChannelCode(channelCode);
            growthAttributionService.track(event);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void retryFailedReward(MtGrowthReward reward) {
        try {
            // 从 rewardJson 中解析奖励信息
            GrowthRewardConfigDto.RewardItem rewardItem = new GrowthRewardConfigDto.RewardItem();
            rewardItem.setType(reward.getRewardType());
            rewardItem.setPoint(reward.getPoint());
            rewardItem.setCouponId(reward.getCouponId());
            rewardItem.setAmount(reward.getAmount());

            if ("POINT".equals(reward.getRewardType()) && reward.getPoint() != null && reward.getPoint() > 0) {
                MtPoint point = new MtPoint();
                point.setUserId(reward.getUserId());
                point.setStoreId(reward.getStoreId());
                point.setMerchantId(reward.getMerchantId());
                point.setOrderSn(reward.getOrderSn());
                point.setAmount(reward.getPoint());
                point.setDescription("增长活动奖励(重试)-" + reward.getTargetType());
                point.setOperator("growth");
                pointService.addPoint(point);
            }
            if ("COUPON".equals(reward.getRewardType()) && reward.getCouponId() != null && reward.getCouponId() > 0) {
                couponService.sendCoupon(reward.getCouponId(), reward.getUserId(), 1, true, "GR" + reward.getId(), buildGrowthAccount(reward.getMerchantId(), reward.getStoreId()));
            }

            // 重试成功，更新状态
            reward.setRewardStatus(GrowthRewardStatusEnum.GRANTED.getKey());
            reward.setFailReason(null);
            reward.setGrantTime(new Date());
            reward.setUpdateTime(new Date());
            mtGrowthRewardMapper.updateById(reward);
            logger.info("奖励重试发放成功, rewardId={}", reward.getId());
        } catch (Exception e) {
            logger.error("奖励重试发放失败, rewardId={}", reward.getId(), e);
            reward.setFailReason("重试失败: " + e.getMessage());
            reward.setUpdateTime(new Date());
            // retry_count + 1 will be handled by the job via reflection or direct field access
            mtGrowthRewardMapper.updateById(reward);
        }
    }

    private GrowthRewardDto processPaymentRewards(Integer merchantId, Integer storeId,
                                                     Integer userId, Integer orderId, String orderSn,
                                                     BigDecimal orderAmount) {
        List<MtGrowthActivity> activities = growthRuleEngine.matchActivities(merchantId, storeId, "PAY", userId, null, null, orderAmount);

        GrowthAttributionDto attribution = growthAttributionService.getAttribution(userId);
        Integer invitorUserId = null;
        if (attribution != null && StringUtil.isNotEmpty(attribution.getShareId())) {
            try {
                invitorUserId = Integer.parseInt(attribution.getShareId());
            } catch (NumberFormatException ignored) {
            }
        }
        if (invitorUserId != null && invitorUserId.equals(userId)) {
            growthRiskService.logRisk(merchantId, storeId, 0, 0, 0L, userId, orderId, "SELF_INVITE", "HIGH", "用户不能邀请自己");
            invitorUserId = null;
        }
        MtGrowthChannel channel = attribution == null ? null : resolveChannel(merchantId, storeId, attribution.getChannelCode());

        GrowthRewardDto result = null;
        for (MtGrowthActivity activity : activities) {
            GrowthRewardConfigDto rewardConfig = growthRuleEngine.getRewardConfig(activity);
            String type = activity.getType();

            if ("INVITE".equals(type)) {
                result = processInviteReward(activity, rewardConfig, userId, invitorUserId, orderId, orderSn, orderAmount, merchantId, storeId, channel, attribution);
            } else if ("BIRTHDAY".equals(type)) {
                // Birthday rewards: check user birthday against rule daysBefore/daysAfter
                GrowthRuleDto bRule = growthRuleEngine.getRuleConfig(activity);
                if (isUserBirthdayInRange(userId, bRule) && !hasReceivedForOrder(userId, activity.getId(), "BIRTHDAY", orderId)) {
                    GrowthRewardConfigDto.RewardItem rewardItem = resolveReceiveRewardItem(rewardConfig);
                    if (rewardItem != null) {
                        result = grantReward(activity.getId(), userId, null, "BIRTHDAY", orderId, orderSn, orderAmount,
                                rewardItem, merchantId, storeId, channel, attribution == null ? null : attribution.getChannelCode());
                    }
                }
            } else if ("NEW_PRODUCT".equals(type)) {
                // NEW_PRODUCT rewards: check if order contains the specified goods
                GrowthRuleDto npRule = growthRuleEngine.getRuleConfig(activity);
                if (isOrderContainsNewGoods(orderId, npRule) && !hasReceivedForOrder(userId, activity.getId(), "NEW_PRODUCT", orderId)) {
                    GrowthRewardConfigDto.RewardItem rewardItem = resolveReceiveRewardItem(rewardConfig);
                    if (rewardItem != null) {
                        result = grantReward(activity.getId(), userId, null, "NEW_PRODUCT", orderId, orderSn, orderAmount,
                                rewardItem, merchantId, storeId, channel, attribution == null ? null : attribution.getChannelCode());
                    }
                }
            } else if (!"STAMP".equals(type)) {
                GrowthRewardConfigDto.RewardItem rewardItem = resolveReceiveRewardItem(rewardConfig);
                if (rewardItem != null && !hasReceivedForOrder(userId, activity.getId(), "SELF", orderId)) {
                    result = grantReward(activity.getId(), userId, invitorUserId, "SELF", orderId, orderSn, orderAmount,
                            rewardItem, merchantId, storeId, channel, attribution == null ? null : attribution.getChannelCode());
                }
            }
        }
        return result;
    }

    private GrowthRewardDto processInviteReward(MtGrowthActivity activity, GrowthRewardConfigDto config,
                                                  Integer userId, Integer invitorUserId,
                                                  Integer orderId, String orderSn, BigDecimal orderAmount,
                                                  Integer merchantId, Integer storeId, MtGrowthChannel channel,
                                                  GrowthAttributionDto attribution) {
        GrowthRuleDto rule = growthRuleEngine.getRuleConfig(activity);
        if (rule != null && "FIRST_PAY".equals(rule.getTrigger()) && hasReceived(userId, activity.getId(), "INVITEE")) {
            growthRiskService.logRisk(merchantId, storeId, activity.getId(), channel == null ? 0 : channel.getId(), 0L, userId, orderId, "DUPLICATE_FIRST_PAY", "MEDIUM", "用户已领取过首单奖励");
            return null;
        }
        // 被邀请人奖励
        if (config.getInviteeReward() != null) {
            grantReward(activity.getId(), userId, invitorUserId, "INVITEE", orderId, orderSn,
                    orderAmount, config.getInviteeReward(), merchantId, storeId, channel, attribution == null ? null : attribution.getChannelCode());
        }
        // 邀请人奖励
        if (invitorUserId != null && invitorUserId > 0 && config.getInvitorReward() != null) {
            long invitorCount = countInvitorRewards(invitorUserId, activity.getId());
            if (rule.getMaxRewardPerInvitor() == null || rule.getMaxRewardPerInvitor() <= 0
                    || invitorCount < rule.getMaxRewardPerInvitor()) {
                grantReward(activity.getId(), invitorUserId, invitorUserId, "INVITOR", orderId, orderSn,
                        orderAmount, config.getInvitorReward(), merchantId, storeId, channel, attribution == null ? null : attribution.getChannelCode());
            }
        }
        GrowthRewardDto dto = new GrowthRewardDto();
        dto.setStatus("GRANTED");
        dto.setOrderId(orderId);
        return dto;
    }

    private GrowthRewardDto grantReward(Integer activityId, Integer userId, Integer invitorUserId,
                                          String targetType, Integer orderId, String orderSn,
                                          BigDecimal orderAmount, GrowthRewardConfigDto.RewardItem rewardItem,
                                          Integer merchantId, Integer storeId, MtGrowthChannel channel, String channelCode) {
        MtGrowthReward reward = new MtGrowthReward();
        reward.setMerchantId(merchantId);
        reward.setStoreId(storeId);
        reward.setActivityId(activityId);
        reward.setChannelId(channel == null ? 0 : channel.getId());
        reward.setChannelCode(StringUtil.isNotEmpty(channelCode) ? channelCode : (channel == null ? null : channel.getCode()));
        reward.setEventId(0L);
        reward.setUserId(userId);
        reward.setInvitorUserId(invitorUserId);
        reward.setTargetType(targetType);
        reward.setOrderId(orderId != null ? orderId : 0);
        reward.setOrderSn(orderSn);
        reward.setOrderAmount(orderAmount);
        reward.setRewardType(rewardItem.getType() != null ? rewardItem.getType() : "POINT");

        // 计算奖励价值用于风控检查
        BigDecimal rewardValue = BigDecimal.ZERO;
        if (rewardItem.getPoint() != null) {
            rewardValue = rewardValue.add(new BigDecimal(rewardItem.getPoint()));
        }
        if (rewardItem.getAmount() != null) {
            rewardValue = rewardValue.add(rewardItem.getAmount());
        }

        // 大额奖励风控：>100 积分或 >10 元需要审核
        boolean needsAudit = rewardValue.compareTo(new BigDecimal("100")) > 0
                || (rewardItem.getAmount() != null && rewardItem.getAmount().compareTo(new BigDecimal("10")) > 0);

        reward.setRewardStatus(needsAudit ? GrowthRewardStatusEnum.AUDITING.getKey() : GrowthRewardStatusEnum.GRANTED.getKey());
        reward.setPoint(rewardItem.getPoint() != null ? rewardItem.getPoint() : 0);
        reward.setCouponId(rewardItem.getCouponId() != null ? rewardItem.getCouponId() : 0);
        reward.setAmount(rewardItem.getAmount() != null ? rewardItem.getAmount() : BigDecimal.ZERO);
        reward.setRewardJson("{\"description\":\"" + (rewardItem.getDescription() != null ? rewardItem.getDescription() : "") + "\"}");
        reward.setGrantTime(needsAudit ? null : new Date());
        reward.setCreateTime(new Date());
        reward.setUpdateTime(new Date());
        MtGrowthReward existingReward = findReceivedForOrder(userId, activityId, targetType, reward.getOrderId());
        if (existingReward != null) {
            return toDto(existingReward);
        }
        mtGrowthRewardMapper.insert(reward);

        // 大额审核中的奖励不直接发放资产
        if (needsAudit) {
            growthRiskService.logRisk(merchantId, storeId, activityId, channel == null ? 0 : channel.getId(),
                    0L, userId, orderId, "LARGE_REWARD", "AUDITING",
                    "大额奖励进入审核流程 userId=" + userId + ", value=" + rewardValue);
            return toDto(reward);
        }

        try {
            if ("POINT".equals(rewardItem.getType()) && rewardItem.getPoint() != null && rewardItem.getPoint() > 0) {
                MtPoint point = new MtPoint();
                point.setUserId(userId);
                point.setStoreId(storeId);
                point.setMerchantId(merchantId);
                point.setOrderSn(orderSn);
                point.setAmount(rewardItem.getPoint());
                point.setDescription("增长活动奖励-" + targetType);
                point.setOperator("growth");
                pointService.addPoint(point);
            }
            if ("COUPON".equals(rewardItem.getType()) && rewardItem.getCouponId() != null && rewardItem.getCouponId() > 0) {
                couponService.sendCoupon(rewardItem.getCouponId(), userId, 1, true, "GR" + reward.getId(), buildGrowthAccount(merchantId, storeId));
            }
        } catch (Exception e) {
            reward.setRewardStatus(GrowthRewardStatusEnum.FAILED.getKey());
            reward.setFailReason(e.getMessage());
            reward.setUpdateTime(new Date());
            mtGrowthRewardMapper.updateById(reward);
        }

        GrowthEventDto event = new GrowthEventDto();
        event.setEventType("pay_reward");
        event.setActivityId(String.valueOf(activityId));
        event.setMerchantId(merchantId);
        event.setStoreId(storeId);
        event.setUserId(userId);
        event.setOrderId(orderId);
        event.setOrderSn(orderSn);
        event.setChannelCode(reward.getChannelCode());
        growthAttributionService.track(event);

        return toDto(reward);
    }

    private void revokeRewardAsset(MtGrowthReward reward, Integer refundId) {
        try {
            if ("POINT".equals(reward.getRewardType()) && reward.getPoint() != null && reward.getPoint() > 0) {
                MtPoint point = new MtPoint();
                point.setUserId(reward.getUserId());
                point.setStoreId(reward.getStoreId());
                point.setMerchantId(reward.getMerchantId());
                point.setOrderSn(reward.getOrderSn());
                point.setAmount(-reward.getPoint());
                point.setDescription("退款撤销增长活动奖励-GR" + reward.getId());
                point.setOperator("growth");
                pointService.addPoint(point);
            }
            if ("COUPON".equals(reward.getRewardType()) && reward.getCouponId() != null && reward.getCouponId() > 0) {
                couponService.removeUserCoupon(null, "GR" + reward.getId(), buildGrowthAccount(reward.getMerchantId(), reward.getStoreId()));
            }
        } catch (Exception e) {
            growthRiskService.logRisk(reward.getMerchantId(), reward.getStoreId(), reward.getActivityId(), reward.getChannelId(),
                    reward.getEventId(), reward.getUserId(), reward.getOrderId(), "REVOKE_FAILED", "HIGH",
                    "退款撤销资产失败 refundId=" + refundId + ", " + e.getMessage());
        }
    }

    private long countInvitorRewards(Integer invitorUserId, Integer activityId) {
        LambdaQueryWrapper<MtGrowthReward> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthReward::getUserId, invitorUserId);
        wrapper.eq(MtGrowthReward::getTargetType, "INVITOR");
        wrapper.eq(MtGrowthReward::getActivityId, activityId);
        wrapper.eq(MtGrowthReward::getRewardStatus, GrowthRewardStatusEnum.GRANTED.getKey());
        return mtGrowthRewardMapper.selectCount(wrapper);
    }

    private boolean hasReceived(Integer userId, Integer activityId, String targetType) {
        LambdaQueryWrapper<MtGrowthReward> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthReward::getUserId, userId);
        wrapper.eq(MtGrowthReward::getActivityId, activityId);
        wrapper.eq(MtGrowthReward::getTargetType, targetType);
        wrapper.ne(MtGrowthReward::getRewardStatus, GrowthRewardStatusEnum.CANCELED.getKey());
        wrapper.ne(MtGrowthReward::getRewardStatus, GrowthRewardStatusEnum.REVOKED.getKey());
        return mtGrowthRewardMapper.selectCount(wrapper) > 0;
    }

    private boolean hasReceivedForOrder(Integer userId, Integer activityId, String targetType, Integer orderId) {
        return findReceivedForOrder(userId, activityId, targetType, orderId) != null;
    }

    private MtGrowthReward findReceivedForOrder(Integer userId, Integer activityId, String targetType, Integer orderId) {
        LambdaQueryWrapper<MtGrowthReward> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthReward::getUserId, userId);
        wrapper.eq(MtGrowthReward::getActivityId, activityId);
        wrapper.eq(MtGrowthReward::getTargetType, targetType);
        wrapper.eq(MtGrowthReward::getOrderId, orderId == null ? 0 : orderId);
        wrapper.ne(MtGrowthReward::getRewardStatus, GrowthRewardStatusEnum.CANCELED.getKey());
        wrapper.ne(MtGrowthReward::getRewardStatus, GrowthRewardStatusEnum.REVOKED.getKey());
        wrapper.last("LIMIT 1");
        List<MtGrowthReward> rewards = mtGrowthRewardMapper.selectList(wrapper);
        return rewards.isEmpty() ? null : rewards.get(0);
    }

    private GrowthRewardConfigDto.RewardItem resolveReceiveRewardItem(GrowthRewardConfigDto config) {
        if (config == null) {
            return null;
        }
        if (config.getInviteeReward() != null) {
            return config.getInviteeReward();
        }
        if (config.getCompletionReward() != null) {
            return config.getCompletionReward();
        }
        return null;
    }

    /**
     * 检查用户生日是否在活动有效期的 daysBefore ~ daysAfter 范围内
     */
    private boolean isUserBirthdayInRange(Integer userId, GrowthRuleDto rule) {
        if (userId == null || rule == null) {
            return false;
        }
        int daysBefore = rule.getDaysBefore() != null ? rule.getDaysBefore() : 0;
        int daysAfter = rule.getDaysAfter() != null ? rule.getDaysAfter() : 0;
        if (daysBefore <= 0 && daysAfter <= 0) {
            return true;
        }

        MtUser user = mtUserMapper.selectById(userId);
        if (user == null || StringUtil.isEmpty(user.getBirthday())) {
            return false;
        }

        try {
            // birthday 字段格式为 "yyyy-MM-dd" 或 "MM-dd"
            String birthdayStr = user.getBirthday();
            Calendar birthdayCal = Calendar.getInstance();
            if (birthdayStr.length() >= 10) {
                // Full date format: yyyy-MM-dd
                String[] parts = birthdayStr.substring(0, 10).split("-");
                birthdayCal.set(Calendar.MONTH, Integer.parseInt(parts[1]) - 1);
                birthdayCal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(parts[2]));
            } else if (birthdayStr.length() >= 5) {
                // Short format: MM-dd
                String[] parts = birthdayStr.substring(0, 5).split("-");
                birthdayCal.set(Calendar.MONTH, Integer.parseInt(parts[0]) - 1);
                birthdayCal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(parts[1]));
            } else {
                return false;
            }

            // Set birthday to this year
            Calendar today = Calendar.getInstance();
            birthdayCal.set(Calendar.YEAR, today.get(Calendar.YEAR));

            // If birthday already passed this year, try next year
            if (daysBefore > 0 && birthdayCal.get(Calendar.DAY_OF_YEAR) < today.get(Calendar.DAY_OF_YEAR) - daysBefore) {
                birthdayCal.add(Calendar.YEAR, 1);
            }

            Calendar startRange = (Calendar) birthdayCal.clone();
            startRange.add(Calendar.DAY_OF_MONTH, -daysBefore);
            Calendar endRange = (Calendar) birthdayCal.clone();
            endRange.add(Calendar.DAY_OF_MONTH, daysAfter);

            // Compare only month and day
            return !today.before(startRange) && !today.after(endRange);
        } catch (Exception e) {
            logger.warn("解析用户生日失败, userId={}, birthday={}", userId, user.getBirthday(), e);
            return false;
        }
    }

    /**
     * 检查订单中是否包含指定的商品
     */
    private boolean isOrderContainsNewGoods(Integer orderId, GrowthRuleDto rule) {
        if (orderId == null || orderId <= 0) {
            return false;
        }
        if (rule == null || rule.getGoodsIds() == null || rule.getGoodsIds().isEmpty()) {
            return false;
        }

        LambdaQueryWrapper<MtOrderGoods> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtOrderGoods::getOrderId, orderId);
        List<MtOrderGoods> orderGoods = mtOrderGoodsMapper.selectList(wrapper);
        if (orderGoods == null || orderGoods.isEmpty()) {
            return false;
        }

        for (MtOrderGoods og : orderGoods) {
            if (og.getGoodsId() != null && rule.getGoodsIds().contains(og.getGoodsId())) {
                return true;
            }
        }
        return false;
    }

    private MtGrowthChannel resolveChannel(Integer merchantId, Integer storeId, String channelCode) {
        if (StringUtil.isEmpty(channelCode) || merchantId == null) {
            return null;
        }
        LambdaQueryWrapper<MtGrowthChannel> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthChannel::getMerchantId, merchantId);
        wrapper.eq(MtGrowthChannel::getCode, channelCode);
        if (storeId != null && storeId > 0) {
            wrapper.and(wq -> wq.eq(MtGrowthChannel::getStoreId, 0).or().eq(MtGrowthChannel::getStoreId, storeId));
        }
        wrapper.last("LIMIT 1");
        List<MtGrowthChannel> channels = mtGrowthChannelMapper.selectList(wrapper);
        return channels.isEmpty() ? null : channels.get(0);
    }

    private Integer parseUserId(String shareId) {
        if (StringUtil.isEmpty(shareId)) {
            return null;
        }
        try {
            return Integer.parseInt(shareId);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private AccountInfo buildGrowthAccount(Integer merchantId, Integer storeId) {
        AccountInfo account = new AccountInfo();
        account.setMerchantId(merchantId);
        account.setStoreId(storeId);
        account.setAccountName("growth");
        account.setRealName("增长活动");
        return account;
    }

    private GrowthRewardDto toDto(MtGrowthReward reward) {
        GrowthRewardDto dto = new GrowthRewardDto();
        dto.setRewardNo("GR" + reward.getId());
        dto.setActivityId(String.valueOf(reward.getActivityId()));
        dto.setMerchantId(reward.getMerchantId());
        dto.setStoreId(reward.getStoreId());
        dto.setUserId(reward.getUserId());
        dto.setInvitorUserId(reward.getInvitorUserId());
        dto.setTargetType(reward.getTargetType());
        dto.setChannelCode(reward.getChannelCode());
        dto.setOrderId(reward.getOrderId());
        dto.setOrderSn(reward.getOrderSn());
        dto.setPointAmount(reward.getPoint());
        dto.setCouponId(reward.getCouponId());
        dto.setStatus(reward.getRewardStatus());
        dto.setRemark(reward.getFailReason());
        dto.setAuditReason(reward.getAuditReason());
        dto.setCreateTime(reward.getCreateTime());
        return dto;
    }
}
