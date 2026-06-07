package com.fuint.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fuint.common.dto.growth.GrowthRewardConfigDto;
import com.fuint.common.dto.growth.GrowthRuleDto;
import com.fuint.common.enums.StatusEnum;
import com.fuint.common.service.GrowthRuleEngine;
import com.fuint.repository.mapper.MtGrowthActivityMapper;
import com.fuint.repository.model.MtGrowthActivity;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor(onConstructor_ = {@Lazy})
public class GrowthRuleEngineImpl implements GrowthRuleEngine {

    private MtGrowthActivityMapper mtGrowthActivityMapper;

    @Override
    public List<MtGrowthActivity> matchActivities(Integer merchantId, Integer storeId,
                                                    String eventType, Integer userId,
                                                    Integer categoryId, String memberTier,
                                                    BigDecimal orderAmount) {
        LambdaQueryWrapper<MtGrowthActivity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthActivity::getStatus, StatusEnum.ENABLED.getKey());
        wrapper.eq(MtGrowthActivity::getMerchantId, merchantId);
        wrapper.and(wq -> wq.eq(MtGrowthActivity::getStoreId, 0).or().eq(MtGrowthActivity::getStoreId, storeId));
        wrapper.le(MtGrowthActivity::getStartTime, new Date());
        wrapper.ge(MtGrowthActivity::getEndTime, new Date());
        List<MtGrowthActivity> candidates = mtGrowthActivityMapper.selectList(wrapper);

        List<MtGrowthActivity> matched = new ArrayList<>();
        for (MtGrowthActivity activity : candidates) {
            if (evaluateRule(activity, eventType, userId, storeId, orderAmount, memberTier, categoryId, null)) {
                matched.add(activity);
            }
        }
        return matched;
    }

    @Override
    public boolean evaluateRule(MtGrowthActivity activity, String eventType, Integer userId,
                                Integer storeId, BigDecimal orderAmount, String memberTier,
                                Integer categoryId, Integer invitorUserId) {
        if (activity == null || !StatusEnum.ENABLED.getKey().equals(activity.getStatus())) {
            return false;
        }
        Date now = new Date();
        if (activity.getStartTime() != null && now.before(activity.getStartTime())) {
            return false;
        }
        if (activity.getEndTime() != null && now.after(activity.getEndTime())) {
            return false;
        }

        GrowthRuleDto rule = getRuleConfig(activity);
        if (rule == null) {
            return true;
        }

        String type = activity.getType();
        switch (type) {
            case "INVITE":
                return evaluateInviteRule(rule, eventType, orderAmount);
            case "STAMP":
                return evaluateStampRule(rule, eventType, orderAmount);
            case "SHARE":
                return evaluateShareRule(rule, eventType);
            case "MEMBER_DAY":
                return evaluateMemberDayRule(rule);
            case "REGISTER":
                return evaluateRegisterRule(rule, eventType);
            case "BIRTHDAY":
                return evaluateBirthdayRule(rule, userId);
            case "NEW_PRODUCT":
                return evaluateNewProductRule(rule, eventType);
            default:
                return evaluateDefaultRule(rule, orderAmount);
        }
    }

    @Override
    public GrowthRewardConfigDto getRewardConfig(MtGrowthActivity activity) {
        return GrowthRewardConfigDto.fromJson(activity.getRewardJson());
    }

    @Override
    public GrowthRuleDto getRuleConfig(MtGrowthActivity activity) {
        return GrowthRuleDto.fromJson(activity.getRuleJson());
    }

    private boolean evaluateInviteRule(GrowthRuleDto rule, String eventType, BigDecimal orderAmount) {
        if (!"PAY".equals(eventType) && !"FIRST_PAY".equals(eventType)) {
            return false;
        }
        if (rule.getTrigger() != null && !"FIRST_PAY".equals(rule.getTrigger()) && !"PAY".equals(rule.getTrigger())) {
            return "PAY".equals(eventType);
        }
        return checkMinOrderAmount(rule, orderAmount);
    }

    private boolean evaluateStampRule(GrowthRuleDto rule, String eventType, BigDecimal orderAmount) {
        if (!"PAY".equals(eventType)) {
            return false;
        }
        return checkMinOrderAmount(rule, orderAmount);
    }

    private boolean evaluateShareRule(GrowthRuleDto rule, String eventType) {
        if (!"SHARE".equals(eventType)) {
            return false;
        }
        return true;
    }

    private boolean evaluateMemberDayRule(GrowthRuleDto rule) {
        if (rule.getMemberDayOfWeek() == null) {
            return true;
        }
        Calendar cal = Calendar.getInstance();
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        // Calendar.DAY_OF_WEEK: Sunday=1, Monday=2...Saturday=7
        // Our convention: Monday=1, Tuesday=2...Sunday=7
        int converted = dayOfWeek == 1 ? 7 : dayOfWeek - 1;
        return converted == rule.getMemberDayOfWeek();
    }

    private boolean evaluateDefaultRule(GrowthRuleDto rule, BigDecimal orderAmount) {
        return checkMinOrderAmount(rule, orderAmount);
    }

    private boolean checkMinOrderAmount(GrowthRuleDto rule, BigDecimal orderAmount) {
        if (rule.getMinOrderAmount() != null && rule.getMinOrderAmount().compareTo(BigDecimal.ZERO) > 0) {
            return orderAmount != null && orderAmount.compareTo(rule.getMinOrderAmount()) >= 0;
        }
        return true;
    }

    private boolean evaluateRegisterRule(GrowthRuleDto rule, String eventType) {
        if (!"REGISTER".equals(eventType)) {
            return false;
        }
        if (rule.getNewUserOnly() != null && !rule.getNewUserOnly()) {
            return true;
        }
        // newUserOnly == true or null, REGISTER event itself means new user
        return true;
    }

    private boolean evaluateBirthdayRule(GrowthRuleDto rule, Integer userId) {
        if (userId == null) {
            return false;
        }
        // Birthday check requires user birthday info; actual validation
        // is performed at the service layer where user data is available.
        // Here we do a preliminary check based on rule configuration.
        return rule.getDaysBefore() != null || rule.getDaysAfter() != null;
    }

    private boolean evaluateNewProductRule(GrowthRuleDto rule, String eventType) {
        if (!"PAY".equals(eventType)) {
            return false;
        }
        if (rule.getGoodsIds() == null || rule.getGoodsIds().isEmpty()) {
            return false;
        }
        // Actual goods check is done at service layer where order goods are available.
        // Here we confirm the rule has goods configured.
        return true;
    }
}
