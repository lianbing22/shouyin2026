package com.fuint.common.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fuint.common.dto.growth.GrowthAttributionDto;
import com.fuint.common.dto.growth.GrowthEventDto;
import com.fuint.common.enums.GrowthRewardStatusEnum;
import com.fuint.common.param.GrowthEventParam;
import com.fuint.common.service.GrowthAttributionService;
import com.fuint.common.service.GrowthRiskService;
import com.fuint.common.service.GrowthService;
import com.fuint.repository.mapper.MtGrowthEventMapper;
import com.fuint.repository.mapper.MtGrowthRewardMapper;
import com.fuint.repository.model.MtGrowthEvent;
import com.fuint.repository.model.MtGrowthReward;
import com.fuint.utils.StringUtil;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor(onConstructor_ = {@Lazy})
public class GrowthAttributionServiceImpl implements GrowthAttributionService {

    private GrowthRiskService growthRiskService;
    private GrowthService growthService;
    private MtGrowthEventMapper mtGrowthEventMapper;

    private MtGrowthRewardMapper mtGrowthRewardMapper;

    @Override
    public GrowthAttributionDto parseAttribution(HttpServletRequest request) {
        GrowthAttributionDto attribution = new GrowthAttributionDto();
        attribution.setActivityId(firstNotEmpty(request.getParameter("activityId"), request.getHeader("activityId")));
        attribution.setChannelCode(firstNotEmpty(request.getParameter("channelCode"), request.getHeader("channelCode")));
        attribution.setSpm(firstNotEmpty(request.getParameter("spm"), request.getHeader("spm")));
        attribution.setScene(firstNotEmpty(request.getParameter("scene"), request.getHeader("scene")));
        attribution.setShareId(firstNotEmpty(request.getParameter("shareId"), request.getHeader("shareId")));
        attribution.setCreateTime(new Date());
        return attribution;
    }

    @Override
    public GrowthAttributionDto parseAttribution(Integer merchantId, Integer storeId, Integer userId, String openId, String shareId, Object source) {
        GrowthAttributionDto attribution = new GrowthAttributionDto();
        attribution.setMerchantId(merchantId);
        attribution.setStoreId(storeId);
        attribution.setUserId(userId);
        attribution.setOpenId(openId);
        attribution.setShareId(shareId);
        if (source instanceof Map) {
            Map map = (Map) source;
            attribution.setActivityId(value(map.get("activityId")));
            attribution.setChannelCode(value(map.get("channelCode")));
            attribution.setSpm(value(map.get("spm")));
            attribution.setScene(value(map.get("scene")));
            attribution.setShareId(firstNotEmpty(value(map.get("shareId")), shareId));
        } else if (source instanceof JSONObject) {
            JSONObject jsonObject = (JSONObject) source;
            attribution.setActivityId(jsonObject.getString("activityId"));
            attribution.setChannelCode(jsonObject.getString("channelCode"));
            attribution.setSpm(jsonObject.getString("spm"));
            attribution.setScene(jsonObject.getString("scene"));
            attribution.setShareId(firstNotEmpty(jsonObject.getString("shareId"), shareId));
        }
        attribution.setCreateTime(new Date());
        return attribution;
    }

    @Override
    public GrowthAttributionDto getAttribution(Integer userId) {
        if (userId == null) {
            return null;
        }
        LambdaQueryWrapper<MtGrowthEvent> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthEvent::getUserId, userId);
        wrapper.eq(MtGrowthEvent::getEventType, "attribution");
        wrapper.orderByDesc(MtGrowthEvent::getId);
        wrapper.last("LIMIT 1");
        List<MtGrowthEvent> events = mtGrowthEventMapper.selectList(wrapper);
        if (events.isEmpty()) {
            return null;
        }
        MtGrowthEvent event = events.get(0);
        GrowthAttributionDto dto = new GrowthAttributionDto();
        dto.setUserId(userId);
        dto.setMerchantId(event.getMerchantId());
        dto.setStoreId(event.getStoreId());
        dto.setCreateTime(event.getCreateTime());
        if (StringUtil.isNotEmpty(event.getEventJson())) {
            try {
                JSONObject json = JSON.parseObject(event.getEventJson());
                dto.setActivityId(json.getString("activityId"));
                dto.setChannelCode(json.getString("channelCode"));
                dto.setSpm(json.getString("spm"));
                dto.setScene(json.getString("scene"));
                dto.setShareId(json.getString("shareId"));
            } catch (Exception ignored) {
            }
        }
        if (StringUtil.isEmpty(dto.getChannelCode())) {
            dto.setChannelCode(event.getChannelCode());
        }
        if (StringUtil.isEmpty(dto.getActivityId()) && event.getActivityId() != null && event.getActivityId() > 0) {
            dto.setActivityId(String.valueOf(event.getActivityId()));
        }
        return dto;
    }

    @Override
    public boolean isNewUser(Integer userId, Integer merchantId) {
        if (userId == null) {
            return true;
        }
        LambdaQueryWrapper<MtGrowthReward> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthReward::getUserId, userId);
        if (merchantId != null && merchantId > 0) {
            wrapper.eq(MtGrowthReward::getMerchantId, merchantId);
        }
        wrapper.eq(MtGrowthReward::getRewardStatus, GrowthRewardStatusEnum.GRANTED.getKey());
        return mtGrowthRewardMapper.selectCount(wrapper) == 0;
    }

    @Override
    public GrowthAttributionDto saveAttribution(GrowthAttributionDto attribution) {
        if (!growthRiskService.allowAttribution(attribution)) {
            return attribution;
        }
        if (attribution.getCreateTime() == null) {
            attribution.setCreateTime(new Date());
        }
        GrowthEventDto event = new GrowthEventDto();
        event.setEventType("attribution");
        event.setActivityId(attribution.getActivityId());
        event.setChannelCode(attribution.getChannelCode());
        event.setSpm(attribution.getSpm());
        event.setScene(attribution.getScene());
        event.setShareId(attribution.getShareId());
        event.setMerchantId(attribution.getMerchantId());
        event.setStoreId(attribution.getStoreId());
        event.setUserId(attribution.getUserId());
        track(event);
        return attribution;
    }

    @Override
    public GrowthEventDto track(GrowthEventDto event) {
        if (!growthRiskService.allowTrack(event)) {
            return event;
        }
        if (StringUtil.isEmpty(event.getEventType()) && StringUtil.isNotEmpty(event.getEventCode())) {
            event.setEventType(event.getEventCode());
        }
        if (StringUtil.isEmpty(event.getEventType())) {
            event.setEventType("visit");
        }
        if (event.getCreateTime() == null) {
            event.setCreateTime(new Date());
        }
        persistEvent(event);
        return event;
    }

    @Override
    public List<GrowthEventDto> recentEvents(Integer userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<MtGrowthEvent> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthEvent::getUserId, userId);
        wrapper.orderByDesc(MtGrowthEvent::getId);
        wrapper.last("LIMIT 50");
        List<MtGrowthEvent> events = mtGrowthEventMapper.selectList(wrapper);
        List<GrowthEventDto> result = new ArrayList<>();
        for (MtGrowthEvent e : events) {
            GrowthEventDto dto = new GrowthEventDto();
            dto.setEventType(e.getEventType());
            dto.setActivityId(e.getActivityId() != null ? String.valueOf(e.getActivityId()) : null);
            dto.setChannelCode(e.getChannelCode());
            dto.setUserId(e.getUserId());
            dto.setOrderId(e.getOrderId());
            dto.setOrderSn(e.getOrderSn());
            dto.setCreateTime(e.getCreateTime());
            result.add(dto);
        }
        return result;
    }

    private String firstNotEmpty(String first, String second) {
        return StringUtil.isNotEmpty(first) ? first : (StringUtil.isNotEmpty(second) ? second : "");
    }

    private String value(Object value) {
        return value == null ? "" : value.toString();
    }

    private void persistEvent(GrowthEventDto event) {
        GrowthEventParam param = new GrowthEventParam();
        param.setMerchantId(event.getMerchantId());
        param.setStoreId(event.getStoreId());
        param.setActivityId(toInteger(event.getActivityId()));
        param.setChannelCode(event.getChannelCode());
        param.setUserId(event.getUserId());
        param.setOrderId(event.getOrderId());
        param.setOrderSn(event.getOrderSn());
        param.setEventType(event.getEventType());
        param.setEventKey(firstNotEmpty(event.getSpm(), event.getScene()));
        JSONObject eventJson = new JSONObject();
        eventJson.put("activityId", event.getActivityId());
        eventJson.put("channelCode", event.getChannelCode());
        eventJson.put("spm", event.getSpm());
        eventJson.put("scene", event.getScene());
        eventJson.put("shareId", event.getShareId());
        eventJson.put("extra", event.getExtra());
        param.setEventJson(eventJson.toJSONString());
        param.setEventTime(event.getCreateTime());
        try {
            growthService.recordEvent(param);
        } catch (Exception e) {
            // 埋点失败不影响主业务流程。
        }
    }

    private Integer toInteger(String value) {
        if (StringUtil.isEmpty(value)) {
            return 0;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
