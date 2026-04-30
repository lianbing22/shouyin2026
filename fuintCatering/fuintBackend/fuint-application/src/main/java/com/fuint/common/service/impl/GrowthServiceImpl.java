package com.fuint.common.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fuint.common.dto.growth.GrowthDashboardDto;
import com.fuint.common.enums.GrowthRewardStatusEnum;
import com.fuint.common.enums.StatusEnum;
import com.fuint.common.param.GrowthActivityPageParam;
import com.fuint.common.param.GrowthActivityParam;
import com.fuint.common.param.GrowthChannelPageParam;
import com.fuint.common.param.GrowthChannelParam;
import com.fuint.common.param.GrowthDashboardParam;
import com.fuint.common.param.GrowthEventParam;
import com.fuint.common.param.GrowthRewardPageParam;
import com.fuint.common.param.GrowthRiskAuditParam;
import com.fuint.common.param.GrowthStampPageParam;
import com.fuint.common.service.GrowthService;
import com.fuint.framework.annoation.OperationServiceLog;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.framework.pagination.PaginationResponse;
import com.fuint.repository.mapper.MtGrowthActivityMapper;
import com.fuint.repository.mapper.MtGrowthChannelMapper;
import com.fuint.repository.mapper.MtGrowthEventMapper;
import com.fuint.repository.mapper.MtGrowthRewardMapper;
import com.fuint.repository.mapper.MtGrowthRiskLogMapper;
import com.fuint.repository.mapper.MtGrowthUserStampMapper;
import com.fuint.repository.model.MtGrowthActivity;
import com.fuint.repository.model.MtGrowthChannel;
import com.fuint.repository.model.MtGrowthEvent;
import com.fuint.repository.model.MtGrowthReward;
import com.fuint.repository.model.MtGrowthRiskLog;
import com.fuint.repository.model.MtGrowthUserStamp;
import com.fuint.utils.StringUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@AllArgsConstructor(onConstructor_ = {@Lazy})
public class GrowthServiceImpl extends ServiceImpl<MtGrowthActivityMapper, MtGrowthActivity> implements GrowthService {

    private MtGrowthActivityMapper mtGrowthActivityMapper;

    private MtGrowthChannelMapper mtGrowthChannelMapper;

    private MtGrowthEventMapper mtGrowthEventMapper;

    private MtGrowthRewardMapper mtGrowthRewardMapper;

    private MtGrowthRiskLogMapper mtGrowthRiskLogMapper;

    private MtGrowthUserStampMapper mtGrowthUserStampMapper;

    @Override
    public PaginationResponse<MtGrowthActivity> queryActivityList(GrowthActivityPageParam param) {
        Page<MtGrowthActivity> pageHelper = PageHelper.startPage(param.getPage(), param.getPageSize());
        LambdaQueryWrapper<MtGrowthActivity> wrapper = Wrappers.lambdaQuery();
        wrapper.ne(MtGrowthActivity::getStatus, StatusEnum.DISABLE.getKey());
        if (param.getMerchantId() != null && param.getMerchantId() > 0) {
            wrapper.eq(MtGrowthActivity::getMerchantId, param.getMerchantId());
        }
        if (param.getStoreId() != null && param.getStoreId() > 0) {
            wrapper.and(wq -> wq.eq(MtGrowthActivity::getStoreId, 0).or().eq(MtGrowthActivity::getStoreId, param.getStoreId()));
        }
        if (StringUtils.isNotBlank(param.getName())) {
            wrapper.like(MtGrowthActivity::getName, param.getName());
        }
        if (StringUtils.isNotBlank(param.getType())) {
            wrapper.eq(MtGrowthActivity::getType, param.getType());
        }
        if (StringUtils.isNotBlank(param.getStatus())) {
            wrapper.eq(MtGrowthActivity::getStatus, param.getStatus());
        }
        wrapper.orderByDesc(MtGrowthActivity::getId);
        List<MtGrowthActivity> dataList = mtGrowthActivityMapper.selectList(wrapper);
        return buildPage(dataList, pageHelper, param.getPage(), param.getPageSize(), MtGrowthActivity.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @OperationServiceLog(description = "保存增长活动")
    public MtGrowthActivity saveActivity(GrowthActivityParam param) throws BusinessCheckException {
        if (param.getMerchantId() == null || param.getMerchantId() <= 0) {
            throw new BusinessCheckException("所属商户不能为空");
        }
        if (StringUtil.isEmpty(param.getName())) {
            throw new BusinessCheckException("活动名称不能为空");
        }
        if (StringUtil.isEmpty(param.getType())) {
            throw new BusinessCheckException("活动类型不能为空");
        }
        validateJson(param.getRuleJson(), "活动规则JSON");
        validateJson(param.getRewardJson(), "奖励JSON");
        Date now = new Date();
        MtGrowthActivity activity = param.getId() == null ? new MtGrowthActivity() : mtGrowthActivityMapper.selectById(param.getId());
        if (activity == null) {
            throw new BusinessCheckException("增长活动不存在");
        }
        if (activity.getId() != null && activity.getMerchantId() != null && !activity.getMerchantId().equals(param.getMerchantId())) {
            throw new BusinessCheckException("无权修改该增长活动");
        }
        BeanUtils.copyProperties(param, activity);
        activity.setStoreId(activity.getStoreId() == null ? 0 : activity.getStoreId());
        activity.setStatus(StringUtil.isEmpty(activity.getStatus()) ? StatusEnum.ENABLED.getKey() : activity.getStatus());
        activity.setUpdateTime(now);
        if (activity.getId() == null) {
            activity.setCreateTime(now);
            mtGrowthActivityMapper.insert(activity);
        } else {
            mtGrowthActivityMapper.updateById(activity);
        }
        return activity;
    }

    @Override
    @OperationServiceLog(description = "更新增长活动状态")
    public MtGrowthActivity updateActivityStatus(Integer id, String status) throws BusinessCheckException {
        if (id == null || id <= 0) {
            throw new BusinessCheckException("活动ID不能为空");
        }
        if (StringUtil.isEmpty(status)) {
            throw new BusinessCheckException("状态不能为空");
        }
        MtGrowthActivity activity = mtGrowthActivityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessCheckException("增长活动不存在");
        }
        activity.setStatus(status);
        activity.setUpdateTime(new Date());
        mtGrowthActivityMapper.updateById(activity);
        return activity;
    }

    @Override
    public MtGrowthActivity getActivityById(Integer id) {
        if (id == null || id <= 0) {
            return null;
        }
        return mtGrowthActivityMapper.selectById(id);
    }

    @Override
    public PaginationResponse<MtGrowthChannel> queryChannelList(GrowthChannelPageParam param) {
        Page<MtGrowthChannel> pageHelper = PageHelper.startPage(param.getPage(), param.getPageSize());
        LambdaQueryWrapper<MtGrowthChannel> wrapper = Wrappers.lambdaQuery();
        wrapper.ne(MtGrowthChannel::getStatus, StatusEnum.DISABLE.getKey());
        if (param.getMerchantId() != null && param.getMerchantId() > 0) {
            wrapper.eq(MtGrowthChannel::getMerchantId, param.getMerchantId());
        }
        if (param.getStoreId() != null && param.getStoreId() > 0) {
            wrapper.and(wq -> wq.eq(MtGrowthChannel::getStoreId, 0).or().eq(MtGrowthChannel::getStoreId, param.getStoreId()));
        }
        if (param.getActivityId() != null && param.getActivityId() > 0) {
            wrapper.eq(MtGrowthChannel::getActivityId, param.getActivityId());
        }
        if (StringUtils.isNotBlank(param.getCode())) {
            wrapper.like(MtGrowthChannel::getCode, param.getCode());
        }
        if (StringUtils.isNotBlank(param.getName())) {
            wrapper.like(MtGrowthChannel::getName, param.getName());
        }
        if (StringUtils.isNotBlank(param.getType())) {
            wrapper.eq(MtGrowthChannel::getType, param.getType());
        }
        if (StringUtils.isNotBlank(param.getStatus())) {
            wrapper.eq(MtGrowthChannel::getStatus, param.getStatus());
        }
        wrapper.orderByDesc(MtGrowthChannel::getId);
        List<MtGrowthChannel> dataList = mtGrowthChannelMapper.selectList(wrapper);
        return buildPage(dataList, pageHelper, param.getPage(), param.getPageSize(), MtGrowthChannel.class);
    }

    @Override
    public MtGrowthChannel getChannelById(Integer id) {
        if (id == null || id <= 0) {
            return null;
        }
        return mtGrowthChannelMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @OperationServiceLog(description = "保存增长渠道")
    public MtGrowthChannel saveChannel(GrowthChannelParam param) throws BusinessCheckException {
        if (param.getMerchantId() == null || param.getMerchantId() <= 0) {
            throw new BusinessCheckException("所属商户不能为空");
        }
        if (StringUtil.isEmpty(param.getCode())) {
            throw new BusinessCheckException("渠道编码不能为空");
        }
        if (StringUtil.isEmpty(param.getName())) {
            throw new BusinessCheckException("渠道名称不能为空");
        }
        Date now = new Date();
        MtGrowthChannel channel = param.getId() == null ? new MtGrowthChannel() : mtGrowthChannelMapper.selectById(param.getId());
        if (channel == null) {
            throw new BusinessCheckException("增长渠道不存在");
        }
        if (channel.getId() != null && channel.getMerchantId() != null && !channel.getMerchantId().equals(param.getMerchantId())) {
            throw new BusinessCheckException("无权修改该增长渠道");
        }
        BeanUtils.copyProperties(param, channel);
        channel.setStoreId(channel.getStoreId() == null ? 0 : channel.getStoreId());
        channel.setActivityId(channel.getActivityId() == null ? 0 : channel.getActivityId());
        channel.setType(StringUtil.isEmpty(channel.getType()) ? "DEFAULT" : channel.getType());
        channel.setStatus(StringUtil.isEmpty(channel.getStatus()) ? StatusEnum.ENABLED.getKey() : channel.getStatus());
        channel.setUpdateTime(now);
        if (channel.getId() == null) {
            channel.setCreateTime(now);
            mtGrowthChannelMapper.insert(channel);
        } else {
            mtGrowthChannelMapper.updateById(channel);
        }
        return channel;
    }

    @Override
    @OperationServiceLog(description = "记录增长事件")
    public MtGrowthEvent recordEvent(GrowthEventParam param) throws BusinessCheckException {
        if (param.getMerchantId() == null || param.getMerchantId() <= 0) {
            throw new BusinessCheckException("所属商户不能为空");
        }
        if (StringUtil.isEmpty(param.getEventType())) {
            throw new BusinessCheckException("事件类型不能为空");
        }
        Date now = new Date();
        MtGrowthEvent event = new MtGrowthEvent();
        BeanUtils.copyProperties(param, event);
        event.setStoreId(event.getStoreId() == null ? 0 : event.getStoreId());
        event.setActivityId(event.getActivityId() == null ? 0 : event.getActivityId());
        event.setChannelId(event.getChannelId() == null ? 0 : event.getChannelId());
        event.setUserId(event.getUserId() == null ? 0 : event.getUserId());
        event.setOrderId(event.getOrderId() == null ? 0 : event.getOrderId());
        event.setEventTime(event.getEventTime() == null ? now : event.getEventTime());
        event.setCreateTime(now);
        mtGrowthEventMapper.insert(event);
        return event;
    }

    @Override
    public GrowthDashboardDto getDashboard(GrowthDashboardParam param) {
        GrowthDashboardDto dashboard = new GrowthDashboardDto();
        dashboard.setActivityCount(toLong(mtGrowthActivityMapper.selectCount(activityScope(param, false))));
        dashboard.setActiveActivityCount(toLong(mtGrowthActivityMapper.selectCount(activityScope(param, true))));
        dashboard.setChannelCount(toLong(mtGrowthChannelMapper.selectCount(channelScope(param))));
        dashboard.setEventCount(toLong(mtGrowthEventMapper.selectCount(eventScope(param))));
        dashboard.setRewardCount(toLong(mtGrowthRewardMapper.selectCount(rewardScope(param, null))));
        dashboard.setPendingRewardCount(toLong(mtGrowthRewardMapper.selectCount(rewardScope(param, GrowthRewardStatusEnum.PENDING.getKey()))));
        dashboard.setGrantedRewardCount(toLong(mtGrowthRewardMapper.selectCount(rewardScope(param, GrowthRewardStatusEnum.GRANTED.getKey()))));
        dashboard.setRiskCount(toLong(mtGrowthRiskLogMapper.selectCount(riskScope(param))));

        // 漏斗数据
        List<GrowthDashboardDto.FunnelStep> funnel = new ArrayList<>();
        String[] funnelEventTypes = {"page_view", "visit", "share", "register", "pay_reward"};
        String[] funnelNames = {"曝光", "访问", "分享", "注册", "下单"};
        for (int i = 0; i < funnelEventTypes.length; i++) {
            LambdaQueryWrapper<MtGrowthEvent> ew = eventScope(param);
            ew.eq(MtGrowthEvent::getEventType, funnelEventTypes[i]);
            GrowthDashboardDto.FunnelStep step = new GrowthDashboardDto.FunnelStep();
            step.setName(funnelNames[i]);
            step.setValue(toLong(mtGrowthEventMapper.selectCount(ew)));
            funnel.add(step);
        }
        dashboard.setFunnelList(funnel);

        // 奖励成本
        LambdaQueryWrapper<MtGrowthReward> costWrapper = rewardScope(param, GrowthRewardStatusEnum.GRANTED.getKey());
        List<MtGrowthReward> grantedRewards = mtGrowthRewardMapper.selectList(costWrapper);
        BigDecimal totalCost = BigDecimal.ZERO;
        for (MtGrowthReward r : grantedRewards) {
            if (r.getPoint() != null && r.getPoint() > 0) {
                totalCost = totalCost.add(new BigDecimal(r.getPoint()).multiply(new BigDecimal("0.01")));
            }
            if (r.getAmount() != null) {
                totalCost = totalCost.add(r.getAmount());
            }
        }
        dashboard.setTotalCost(totalCost);
        dashboard.setChannelRank(buildChannelRank(param));

        return dashboard;
    }

    @Override
    public PaginationResponse<MtGrowthReward> queryRewardList(GrowthRewardPageParam param) {
        Page<MtGrowthReward> pageHelper = PageHelper.startPage(param.getPage(), param.getPageSize());
        LambdaQueryWrapper<MtGrowthReward> wrapper = Wrappers.lambdaQuery();
        if (param.getMerchantId() != null && param.getMerchantId() > 0) {
            wrapper.eq(MtGrowthReward::getMerchantId, param.getMerchantId());
        }
        if (param.getStoreId() != null && param.getStoreId() > 0) {
            wrapper.eq(MtGrowthReward::getStoreId, param.getStoreId());
        }
        if (param.getActivityId() != null && param.getActivityId() > 0) {
            wrapper.eq(MtGrowthReward::getActivityId, param.getActivityId());
        }
        if (param.getChannelId() != null && param.getChannelId() > 0) {
            wrapper.eq(MtGrowthReward::getChannelId, param.getChannelId());
        }
        if (param.getUserId() != null && param.getUserId() > 0) {
            wrapper.eq(MtGrowthReward::getUserId, param.getUserId());
        }
        if (param.getOrderId() != null && param.getOrderId() > 0) {
            wrapper.eq(MtGrowthReward::getOrderId, param.getOrderId());
        }
        if (StringUtils.isNotBlank(param.getRewardType())) {
            wrapper.eq(MtGrowthReward::getRewardType, param.getRewardType());
        }
        if (StringUtils.isNotBlank(param.getRewardStatus())) {
            wrapper.eq(MtGrowthReward::getRewardStatus, param.getRewardStatus());
        }
        wrapper.orderByDesc(MtGrowthReward::getId);
        List<MtGrowthReward> dataList = mtGrowthRewardMapper.selectList(wrapper);
        return buildPage(dataList, pageHelper, param.getPage(), param.getPageSize(), MtGrowthReward.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MtGrowthReward auditReward(GrowthRiskAuditParam param, String operator) throws BusinessCheckException {
        if (param == null || param.getRewardId() == null || param.getRewardId() <= 0) {
            throw new BusinessCheckException("奖励ID不能为空");
        }
        MtGrowthReward reward = mtGrowthRewardMapper.selectById(param.getRewardId());
        if (reward == null) {
            throw new BusinessCheckException("奖励记录不存在");
        }
        String action = StringUtil.isEmpty(param.getAction()) ? "" : param.getAction().toUpperCase();
        if ("APPROVE".equals(action)) {
            reward.setRewardStatus(GrowthRewardStatusEnum.GRANTED.getKey());
        } else if ("REJECT".equals(action)) {
            reward.setRewardStatus(GrowthRewardStatusEnum.CANCELED.getKey());
            reward.setFailReason(param.getReason());
        } else {
            throw new BusinessCheckException("审核动作不正确");
        }
        reward.setAuditReason(param.getReason());
        reward.setUpdateTime(new Date());
        mtGrowthRewardMapper.updateById(reward);

        MtGrowthRiskLog risk = new MtGrowthRiskLog();
        risk.setMerchantId(reward.getMerchantId());
        risk.setStoreId(reward.getStoreId());
        risk.setActivityId(reward.getActivityId());
        risk.setChannelId(reward.getChannelId());
        risk.setEventId(reward.getEventId());
        risk.setUserId(reward.getUserId());
        risk.setOrderId(reward.getOrderId());
        risk.setRiskType("REWARD_AUDIT");
        risk.setRiskLevel("LOW");
        risk.setStatus("APPROVE".equals(action) ? "APPROVED" : "REJECTED");
        risk.setReason((operator == null ? "growth" : operator) + ":" + (param.getReason() == null ? "" : param.getReason()));
        risk.setCreateTime(new Date());
        risk.setUpdateTime(new Date());
        mtGrowthRiskLogMapper.insert(risk);
        return reward;
    }

    private LambdaQueryWrapper<MtGrowthActivity> activityScope(GrowthDashboardParam param, boolean onlyActive) {
        LambdaQueryWrapper<MtGrowthActivity> wrapper = Wrappers.lambdaQuery();
        wrapper.ne(MtGrowthActivity::getStatus, StatusEnum.DISABLE.getKey());
        if (onlyActive) {
            wrapper.eq(MtGrowthActivity::getStatus, StatusEnum.ENABLED.getKey());
        }
        if (param.getMerchantId() != null && param.getMerchantId() > 0) {
            wrapper.eq(MtGrowthActivity::getMerchantId, param.getMerchantId());
        }
        if (param.getStoreId() != null && param.getStoreId() > 0) {
            wrapper.and(wq -> wq.eq(MtGrowthActivity::getStoreId, 0).or().eq(MtGrowthActivity::getStoreId, param.getStoreId()));
        }
        if (param.getActivityId() != null && param.getActivityId() > 0) {
            wrapper.eq(MtGrowthActivity::getId, param.getActivityId());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<MtGrowthChannel> channelScope(GrowthDashboardParam param) {
        LambdaQueryWrapper<MtGrowthChannel> wrapper = Wrappers.lambdaQuery();
        wrapper.ne(MtGrowthChannel::getStatus, StatusEnum.DISABLE.getKey());
        if (param.getMerchantId() != null && param.getMerchantId() > 0) {
            wrapper.eq(MtGrowthChannel::getMerchantId, param.getMerchantId());
        }
        if (param.getStoreId() != null && param.getStoreId() > 0) {
            wrapper.and(wq -> wq.eq(MtGrowthChannel::getStoreId, 0).or().eq(MtGrowthChannel::getStoreId, param.getStoreId()));
        }
        if (param.getActivityId() != null && param.getActivityId() > 0) {
            wrapper.eq(MtGrowthChannel::getActivityId, param.getActivityId());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<MtGrowthEvent> eventScope(GrowthDashboardParam param) {
        LambdaQueryWrapper<MtGrowthEvent> wrapper = Wrappers.lambdaQuery();
        if (param.getMerchantId() != null && param.getMerchantId() > 0) {
            wrapper.eq(MtGrowthEvent::getMerchantId, param.getMerchantId());
        }
        if (param.getStoreId() != null && param.getStoreId() > 0) {
            wrapper.eq(MtGrowthEvent::getStoreId, param.getStoreId());
        }
        if (param.getActivityId() != null && param.getActivityId() > 0) {
            wrapper.eq(MtGrowthEvent::getActivityId, param.getActivityId());
        }
        if (param.getBeginTime() != null) {
            wrapper.ge(MtGrowthEvent::getEventTime, param.getBeginTime());
        }
        if (param.getEndTime() != null) {
            wrapper.le(MtGrowthEvent::getEventTime, param.getEndTime());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<MtGrowthReward> rewardScope(GrowthDashboardParam param, String rewardStatus) {
        LambdaQueryWrapper<MtGrowthReward> wrapper = Wrappers.lambdaQuery();
        if (param.getMerchantId() != null && param.getMerchantId() > 0) {
            wrapper.eq(MtGrowthReward::getMerchantId, param.getMerchantId());
        }
        if (param.getStoreId() != null && param.getStoreId() > 0) {
            wrapper.eq(MtGrowthReward::getStoreId, param.getStoreId());
        }
        if (param.getActivityId() != null && param.getActivityId() > 0) {
            wrapper.eq(MtGrowthReward::getActivityId, param.getActivityId());
        }
        if (StringUtils.isNotBlank(rewardStatus)) {
            wrapper.eq(MtGrowthReward::getRewardStatus, rewardStatus);
        }
        if (param.getBeginTime() != null) {
            wrapper.ge(MtGrowthReward::getCreateTime, param.getBeginTime());
        }
        if (param.getEndTime() != null) {
            wrapper.le(MtGrowthReward::getCreateTime, param.getEndTime());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<MtGrowthRiskLog> riskScope(GrowthDashboardParam param) {
        LambdaQueryWrapper<MtGrowthRiskLog> wrapper = Wrappers.lambdaQuery();
        if (param.getMerchantId() != null && param.getMerchantId() > 0) {
            wrapper.eq(MtGrowthRiskLog::getMerchantId, param.getMerchantId());
        }
        if (param.getStoreId() != null && param.getStoreId() > 0) {
            wrapper.eq(MtGrowthRiskLog::getStoreId, param.getStoreId());
        }
        if (param.getActivityId() != null && param.getActivityId() > 0) {
            wrapper.eq(MtGrowthRiskLog::getActivityId, param.getActivityId());
        }
        if (param.getBeginTime() != null) {
            wrapper.ge(MtGrowthRiskLog::getCreateTime, param.getBeginTime());
        }
        if (param.getEndTime() != null) {
            wrapper.le(MtGrowthRiskLog::getCreateTime, param.getEndTime());
        }
        return wrapper;
    }

    private Long toLong(Integer count) {
        return count == null ? 0L : count.longValue();
    }

    private List<Map<String, Object>> buildChannelRank(GrowthDashboardParam param) {
        List<Map<String, Object>> result = new ArrayList<>();
        List<MtGrowthChannel> channels = mtGrowthChannelMapper.selectList(channelScope(param));
        for (MtGrowthChannel channel : channels) {
            LambdaQueryWrapper<MtGrowthEvent> ew = eventScope(param);
            ew.eq(MtGrowthEvent::getChannelCode, channel.getCode());
            List<MtGrowthEvent> events = mtGrowthEventMapper.selectList(ew);

            LambdaQueryWrapper<MtGrowthReward> rw = rewardScope(param, null);
            rw.and(wq -> wq.eq(MtGrowthReward::getChannelId, channel.getId()).or().eq(MtGrowthReward::getChannelCode, channel.getCode()));
            List<MtGrowthReward> rewards = mtGrowthRewardMapper.selectList(rw);

            Set<Integer> users = new HashSet<>();
            for (MtGrowthEvent event : events) {
                if (event.getUserId() != null && event.getUserId() > 0) {
                    users.add(event.getUserId());
                }
            }

            BigDecimal orderAmount = BigDecimal.ZERO;
            BigDecimal rewardCost = BigDecimal.ZERO;
            int orderNum = 0;
            for (MtGrowthReward reward : rewards) {
                if (reward.getOrderId() != null && reward.getOrderId() > 0) {
                    orderNum++;
                }
                if (reward.getOrderAmount() != null) {
                    orderAmount = orderAmount.add(reward.getOrderAmount());
                }
                if (reward.getPoint() != null && reward.getPoint() > 0) {
                    rewardCost = rewardCost.add(new BigDecimal(reward.getPoint()).multiply(new BigDecimal("0.01")));
                }
                if (reward.getAmount() != null) {
                    rewardCost = rewardCost.add(reward.getAmount());
                }
            }

            Map<String, Object> row = new HashMap<>();
            row.put("channelId", channel.getId());
            row.put("channelCode", channel.getCode());
            row.put("channelName", channel.getName());
            row.put("name", channel.getName());
            row.put("eventNum", events.size());
            row.put("userNum", users.size());
            row.put("orderNum", orderNum);
            row.put("orderAmount", orderAmount);
            row.put("rewardCost", rewardCost);
            row.put("roi", rewardCost.compareTo(BigDecimal.ZERO) > 0 ? orderAmount.divide(rewardCost, 2, BigDecimal.ROUND_HALF_UP) : BigDecimal.ZERO);
            result.add(row);
        }
        return result;
    }

    private void validateJson(String json, String fieldName) throws BusinessCheckException {
        if (StringUtil.isEmpty(json)) {
            return;
        }
        try {
            JSON.parseObject(json);
        } catch (Exception e) {
            throw new BusinessCheckException(fieldName + "格式不正确");
        }
    }

    @Override
    public List<MtGrowthActivity> findActiveActivities(String type, Integer merchantId, Integer storeId) {
        LambdaQueryWrapper<MtGrowthActivity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthActivity::getStatus, StatusEnum.ENABLED.getKey());
        if (merchantId != null && merchantId > 0) {
            wrapper.eq(MtGrowthActivity::getMerchantId, merchantId);
        }
        if (storeId != null && storeId > 0) {
            wrapper.and(wq -> wq.eq(MtGrowthActivity::getStoreId, 0).or().eq(MtGrowthActivity::getStoreId, storeId));
        }
        if (StringUtils.isNotBlank(type)) {
            wrapper.eq(MtGrowthActivity::getType, type);
        }
        wrapper.le(MtGrowthActivity::getStartTime, new Date());
        wrapper.ge(MtGrowthActivity::getEndTime, new Date());
        return mtGrowthActivityMapper.selectList(wrapper);
    }

    @Override
    public PaginationResponse<MtGrowthRiskLog> queryRiskList(GrowthDashboardParam param) {
        Page<MtGrowthRiskLog> pageHelper = PageHelper.startPage(1, 20);
        List<MtGrowthRiskLog> dataList = mtGrowthRiskLogMapper.selectList(riskScope(param));
        return buildPage(dataList, pageHelper, 1, 20, MtGrowthRiskLog.class);
    }

    @Override
    public PaginationResponse<MtGrowthUserStamp> queryUserStamps(GrowthStampPageParam param) {
        Page<MtGrowthUserStamp> pageHelper = PageHelper.startPage(param.getPage(), param.getPageSize());
        LambdaQueryWrapper<MtGrowthUserStamp> wrapper = Wrappers.lambdaQuery();
        if (param.getMerchantId() != null && param.getMerchantId() > 0) {
            wrapper.eq(MtGrowthUserStamp::getMerchantId, param.getMerchantId());
        }
        if (param.getUserId() != null && param.getUserId() > 0) {
            wrapper.eq(MtGrowthUserStamp::getUserId, param.getUserId());
        }
        if (param.getActivityId() != null && param.getActivityId() > 0) {
            wrapper.eq(MtGrowthUserStamp::getActivityId, param.getActivityId());
        }
        if (StringUtils.isNotBlank(param.getStatus())) {
            wrapper.eq(MtGrowthUserStamp::getStatus, param.getStatus());
        }
        wrapper.orderByDesc(MtGrowthUserStamp::getId);
        List<MtGrowthUserStamp> dataList = mtGrowthUserStampMapper.selectList(wrapper);
        return buildPage(dataList, pageHelper, param.getPage(), param.getPageSize(), MtGrowthUserStamp.class);
    }

    private <T> PaginationResponse<T> buildPage(List<T> dataList, Page pageHelper, Integer page, Integer pageSize, Class<T> clazz) {
        PageRequest pageRequest = PageRequest.of(page, pageSize);
        PageImpl pageImpl = new PageImpl(dataList, pageRequest, pageHelper.getTotal());
        PaginationResponse<T> paginationResponse = new PaginationResponse(pageImpl, clazz);
        paginationResponse.setTotalPages(pageHelper.getPages());
        paginationResponse.setTotalElements(pageHelper.getTotal());
        paginationResponse.setContent(dataList);
        return paginationResponse;
    }
}
