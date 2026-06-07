package com.fuint.module.clientApi.controller;

import com.fuint.common.dto.growth.GrowthActivityDto;
import com.fuint.common.dto.growth.GrowthAttributionDto;
import com.fuint.common.dto.growth.GrowthEventDto;
import com.fuint.common.dto.growth.GrowthStampDto;
import com.fuint.common.dto.member.UserInfo;
import com.fuint.common.param.GrowthActivityPageParam;
import com.fuint.common.param.GrowthReceiveRewardParam;
import com.fuint.common.service.GrowthAttributionService;
import com.fuint.common.service.GrowthRewardService;
import com.fuint.common.service.GrowthService;
import com.fuint.common.service.GrowthStampService;
import com.fuint.common.service.MerchantService;
import com.fuint.common.util.TokenUtil;
import com.fuint.framework.pagination.PaginationResponse;
import com.fuint.framework.web.BaseController;
import com.fuint.framework.web.ResponseObject;
import com.fuint.repository.model.MtGrowthActivity;
import com.fuint.utils.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会员端增长接口。
 */
@Api(tags="会员端-增长相关接口")
@RestController
@AllArgsConstructor(onConstructor_ = {@Lazy})
@RequestMapping(value = "/clientApi/growth")
public class ClientGrowthController extends BaseController {

    private GrowthAttributionService growthAttributionService;

    private GrowthRewardService growthRewardService;

    private GrowthService growthService;

    private MerchantService merchantService;

    private GrowthStampService growthStampService;

    @ApiOperation(value = "增长活动列表")
    @RequestMapping(value = "/activityList", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject activityList(HttpServletRequest request) {
        GrowthActivityPageParam param = new GrowthActivityPageParam();
        param.setMerchantId(getMerchantId(request));
        param.setStoreId(getStoreId(request));
        param.setStatus("A");
        PaginationResponse<MtGrowthActivity> page = growthService.queryActivityList(param);
        if (page != null && page.getContent() != null && page.getContent().size() > 0) {
            return getSuccessResult(page.getContent());
        }
        return getSuccessResult(new ArrayList<>());
    }

    @ApiOperation(value = "增长活动详情")
    @RequestMapping(value = "/activityDetail", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject activityDetail(HttpServletRequest request) {
        String activityId = request.getParameter("activityId") == null ? "0" : request.getParameter("activityId");
        if (isInteger(activityId)) {
            MtGrowthActivity activity = growthService.getActivityById(Integer.parseInt(activityId));
            if (activity != null) {
                return getSuccessResult(activity);
            }
        }
        return getFailureResult(201, "活动不存在");
    }

    @ApiOperation(value = "增长埋点")
    @RequestMapping(value = "/track", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject track(HttpServletRequest request, @RequestBody GrowthEventDto event) {
        if (event == null) {
            event = new GrowthEventDto();
        }
        fillCommon(request, event);
        return getSuccessResult(growthAttributionService.track(event));
    }

    @ApiOperation(value = "保存增长归因")
    @RequestMapping(value = "/attribution", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject attribution(HttpServletRequest request, @RequestBody GrowthAttributionDto attribution) {
        if (attribution == null) {
            attribution = growthAttributionService.parseAttribution(request);
        }
        UserInfo userInfo = TokenUtil.getUserInfo();
        if (userInfo != null) {
            attribution.setUserId(userInfo.getId());
        }
        attribution.setMerchantId(getMerchantId(request));
        attribution.setStoreId(getStoreId(request));
        if (attribution.getCreateTime() == null) {
            attribution.setCreateTime(new Date());
        }
        return getSuccessResult(growthAttributionService.saveAttribution(attribution));
    }

    @ApiOperation(value = "增长奖励列表")
    @RequestMapping(value = "/rewardList", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject rewardList() {
        UserInfo userInfo = TokenUtil.getUserInfo();
        Integer userId = userInfo == null ? null : userInfo.getId();
        return getSuccessResult(growthRewardService.rewardList(userId));
    }

    @ApiOperation(value = "增长分享信息")
    @RequestMapping(value = "/shareInfo", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject shareInfo(HttpServletRequest request) {
        UserInfo userInfo = TokenUtil.getUserInfo();
        String activityId = request.getParameter("activityId") == null ? "first-pay" : request.getParameter("activityId");
        String channelCode = request.getParameter("channelCode") == null ? "member_share" : request.getParameter("channelCode");
        String scene = request.getParameter("scene") == null ? "client_share" : request.getParameter("scene");
        String shareId = userInfo == null ? "0" : userInfo.getId().toString();
        String spm = activityId + "." + channelCode + "." + shareId;

        Map<String, Object> result = new HashMap<>();
        result.put("activityId", activityId);
        result.put("channelCode", channelCode);
        result.put("scene", scene);
        result.put("shareId", shareId);
        result.put("spm", spm);
        result.put("query", "activityId=" + activityId + "&channelCode=" + channelCode + "&scene=" + scene + "&shareId=" + shareId + "&spm=" + spm);

        if (isInteger(activityId)) {
            MtGrowthActivity activity = growthService.getActivityById(Integer.parseInt(activityId));
            if (activity != null) {
                result.put("title", activity.getName());
                result.put("description", activity.getDescription());
            }
        }
        return getSuccessResult(result);
    }

    @ApiOperation(value = "分享领券")
    @RequestMapping(value = "/shareReward", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject shareReward(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        UserInfo userInfo = TokenUtil.getUserInfo();
        if (userInfo == null) {
            return getFailureResult(201, "请先登录");
        }
        Integer activityId = params.get("activityId") != null && isInteger(params.get("activityId").toString()) ? Integer.parseInt(params.get("activityId").toString()) : null;
        String channelCode = value(params.get("channelCode"));
        String spm = value(params.get("spm"));
        String shareId = value(params.get("shareId"));
        try {
            return getSuccessResult(growthRewardService.rewardAfterShare(userInfo.getId(), getMerchantId(request), getStoreId(request), activityId, channelCode, spm, shareId));
        } catch (Exception e) {
            return getFailureResult(201, e.getMessage());
        }
    }

    @ApiOperation(value = "通用活动奖励领取")
    @RequestMapping(value = "/receiveReward", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject receiveReward(HttpServletRequest request, @RequestBody GrowthReceiveRewardParam param) {
        UserInfo userInfo = TokenUtil.getUserInfo();
        if (userInfo == null) {
            return getFailureResult(201, "请先登录");
        }
        if (param == null) {
            param = new GrowthReceiveRewardParam();
        }
        try {
            return getSuccessResult(growthRewardService.receiveReward(userInfo.getId(), getMerchantId(request), getStoreId(request),
                    param.getActivityId(), param.getEventType(), param.getChannelCode(), param.getSpm(), param.getShareId()));
        } catch (Exception e) {
            return getFailureResult(201, e.getMessage());
        }
    }

    @ApiOperation(value = "集章卡信息")
    @RequestMapping(value = "/stampCard", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject stampCard(HttpServletRequest request) {
        UserInfo userInfo = TokenUtil.getUserInfo();
        if (userInfo == null) {
            return getFailureResult(201, "请先登录");
        }
        String activityIdStr = request.getParameter("activityId");
        Integer activityId = isInteger(activityIdStr) ? Integer.parseInt(activityIdStr) : null;
        GrowthStampDto stamp = growthStampService.getUserStamp(userInfo.getId(), activityId);
        return getSuccessResult(stamp);
    }

    @ApiOperation(value = "集章卡兑换")
    @RequestMapping(value = "/redeemStamp", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject redeemStamp(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        UserInfo userInfo = TokenUtil.getUserInfo();
        if (userInfo == null) {
            return getFailureResult(201, "请先登录");
        }
        Integer activityId = params.get("activityId") != null ? Integer.parseInt(params.get("activityId").toString()) : null;
        try {
            boolean success = growthStampService.redeemStamp(userInfo.getId(), activityId, getMerchantId(request), getStoreId(request));
            return getSuccessResult(success);
        } catch (Exception e) {
            return getFailureResult(201, e.getMessage());
        }
    }

    @ApiOperation(value = "注册奖励")
    @RequestMapping(value = "/registerReward", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject registerReward(HttpServletRequest request) {
        UserInfo userInfo = TokenUtil.getUserInfo();
        if (userInfo == null) {
            return getFailureResult(201, "请先登录");
        }
        String channelCode = request.getHeader("channelCode");
        try {
            return getSuccessResult(growthRewardService.rewardAfterRegister(userInfo.getId(), getMerchantId(request), getStoreId(request), 0, channelCode));
        } catch (Exception e) {
            return getFailureResult(201, e.getMessage());
        }
    }

    private List<GrowthActivityDto> defaultActivities(HttpServletRequest request) {
        List<GrowthActivityDto> list = new ArrayList<>();
        GrowthActivityDto activity = new GrowthActivityDto();
        activity.setActivityId(request.getParameter("activityId") == null ? "first-pay" : request.getParameter("activityId"));
        activity.setName("首单支付奖励");
        activity.setChannelCode(request.getParameter("channelCode") == null ? "member_share" : request.getParameter("channelCode"));
        activity.setScene(request.getParameter("scene") == null ? "client_share" : request.getParameter("scene"));
        activity.setStatus("A");
        activity.setRewardPoint(10);
        activity.setCouponId(0);
        activity.setBeginTime(new Date());
        list.add(activity);
        return list;
    }

    private void fillCommon(HttpServletRequest request, GrowthEventDto event) {
        UserInfo userInfo = TokenUtil.getUserInfo();
        if (userInfo != null && event.getUserId() == null) {
            event.setUserId(userInfo.getId());
        }
        if (event.getMerchantId() == null) {
            event.setMerchantId(getMerchantId(request));
        }
        if (event.getStoreId() == null) {
            event.setStoreId(getStoreId(request));
        }
        GrowthAttributionDto attribution = growthAttributionService.parseAttribution(request);
        if (StringUtil.isEmpty(event.getActivityId())) {
            event.setActivityId(attribution.getActivityId());
        }
        if (StringUtil.isEmpty(event.getChannelCode())) {
            event.setChannelCode(attribution.getChannelCode());
        }
        if (StringUtil.isEmpty(event.getSpm())) {
            event.setSpm(attribution.getSpm());
        }
        if (StringUtil.isEmpty(event.getScene())) {
            event.setScene(attribution.getScene());
        }
        if (StringUtil.isEmpty(event.getShareId())) {
            event.setShareId(attribution.getShareId());
        }
    }

    private Integer getMerchantId(HttpServletRequest request) {
        String merchantNo = request.getHeader("merchantNo") == null ? "" : request.getHeader("merchantNo");
        return merchantService.getMerchantId(merchantNo);
    }

    private Integer getStoreId(HttpServletRequest request) {
        return StringUtil.isEmpty(request.getHeader("storeId")) ? 0 : Integer.parseInt(request.getHeader("storeId"));
    }

    private boolean isInteger(String value) {
        if (StringUtil.isEmpty(value)) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private String value(Object value) {
        return value == null ? null : value.toString();
    }
}
