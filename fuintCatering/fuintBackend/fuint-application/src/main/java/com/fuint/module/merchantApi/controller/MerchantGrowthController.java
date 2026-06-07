package com.fuint.module.merchantApi.controller;

import com.fuint.common.dto.member.UserInfo;
import com.fuint.common.dto.growth.GrowthChannelQrCodeDto;
import com.fuint.common.enums.GrowthActivityTypeEnum;
import com.fuint.common.enums.GrowthRewardStatusEnum;
import com.fuint.common.enums.StatusEnum;
import com.fuint.common.param.GrowthActivityInfoParam;
import com.fuint.common.param.GrowthActivityPageParam;
import com.fuint.common.param.GrowthActivityParam;
import com.fuint.common.param.GrowthChannelPageParam;
import com.fuint.common.param.GrowthChannelParam;
import com.fuint.common.param.GrowthDashboardParam;
import com.fuint.common.param.GrowthQrCodeParam;
import com.fuint.common.param.GrowthRewardPageParam;
import com.fuint.common.param.GrowthRiskAuditParam;
import com.fuint.common.param.GrowthStampPageParam;
import com.fuint.common.param.StatusParam;
import com.fuint.common.service.GrowthService;
import com.fuint.common.service.MemberService;
import com.fuint.common.service.MerchantService;
import com.fuint.common.service.StaffService;
import com.fuint.common.util.TokenUtil;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.framework.pagination.PaginationResponse;
import com.fuint.framework.web.BaseController;
import com.fuint.framework.web.ResponseObject;
import com.fuint.repository.model.MtGrowthActivity;
import com.fuint.repository.model.MtGrowthChannel;
import com.fuint.repository.model.MtGrowthReward;
import com.fuint.repository.model.MtGrowthRiskLog;
import com.fuint.repository.model.MtGrowthUserStamp;
import com.fuint.repository.model.MtStaff;
import com.fuint.repository.model.MtUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Api(tags="商户端-增长活动相关接口")
@RestController
@AllArgsConstructor(onConstructor_ = {@Lazy})
@RequestMapping(value = "/merchantApi/growth")
public class MerchantGrowthController extends BaseController {

    private GrowthService growthService;

    private MemberService memberService;

    private StaffService staffService;

    private MerchantService merchantService;

    @ApiOperation(value = "获取增长活动列表")
    @RequestMapping(value = "/activityList", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject activityList(HttpServletRequest request, @RequestBody GrowthActivityPageParam param) {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        fillStaffScope(staff, param);
        PaginationResponse<MtGrowthActivity> page = growthService.queryActivityList(param);
        Map<String, Object> result = buildPageResult(page);
        result.put("statusList", StatusEnum.getStatusList(StatusEnum.DISABLE.getKey()));
        result.put("typeList", GrowthActivityTypeEnum.getTypeList());
        return getSuccessResult(result);
    }

    @ApiOperation(value = "保存增长活动")
    @RequestMapping(value = "/saveActivity", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject saveActivity(HttpServletRequest request, @RequestBody GrowthActivityParam param) throws BusinessCheckException {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        param.setMerchantId(staff.getMerchantId());
        if (staff.getStoreId() != null && staff.getStoreId() > 0) {
            param.setStoreId(staff.getStoreId());
        } else if (param.getStoreId() == null) {
            param.setStoreId(0);
        }
        param.setOperator(staff.getRealName());
        return getSuccessResult(growthService.saveActivity(param));
    }

    @ApiOperation(value = "更新增长活动状态")
    @RequestMapping(value = "/updateActivityStatus", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject updateActivityStatus(HttpServletRequest request, @RequestBody StatusParam param) throws BusinessCheckException {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        MtGrowthActivity activity = growthService.getActivityById(param.getId());
        if (activity == null || !staff.getMerchantId().equals(activity.getMerchantId())) {
            return getFailureResult(201, "增长活动不存在或无操作权限");
        }
        if (staff.getStoreId() != null && staff.getStoreId() > 0 && activity.getStoreId() != null && activity.getStoreId() > 0 && !staff.getStoreId().equals(activity.getStoreId())) {
            return getFailureResult(201, "您没有操作权限");
        }
        return getSuccessResult(growthService.updateActivityStatus(param.getId(), param.getStatus()));
    }

    @ApiOperation(value = "获取增长活动详情")
    @RequestMapping(value = "/activityInfo", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject activityInfo(HttpServletRequest request, @RequestBody GrowthActivityInfoParam param) {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        MtGrowthActivity activity = growthService.getActivityById(param.getId());
        if (activity == null || !staff.getMerchantId().equals(activity.getMerchantId())) {
            return getFailureResult(201, "增长活动不存在或无操作权限");
        }
        if (staff.getStoreId() != null && staff.getStoreId() > 0 && activity.getStoreId() != null && activity.getStoreId() > 0 && !staff.getStoreId().equals(activity.getStoreId())) {
            return getFailureResult(201, "您没有操作权限");
        }
        return getSuccessResult(activity);
    }

    @ApiOperation(value = "获取增长渠道列表")
    @RequestMapping(value = "/channelList", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject channelList(HttpServletRequest request, @RequestBody GrowthChannelPageParam param) {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        fillStaffScope(staff, param);
        PaginationResponse<MtGrowthChannel> page = growthService.queryChannelList(param);
        return getSuccessResult(buildPageResult(page));
    }

    @ApiOperation(value = "保存增长渠道")
    @RequestMapping(value = "/saveChannel", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject saveChannel(HttpServletRequest request, @RequestBody GrowthChannelParam param) throws BusinessCheckException {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        param.setMerchantId(staff.getMerchantId());
        if (staff.getStoreId() != null && staff.getStoreId() > 0) {
            param.setStoreId(staff.getStoreId());
        } else if (param.getStoreId() == null) {
            param.setStoreId(0);
        }
        param.setOperator(staff.getRealName());
        return getSuccessResult(growthService.saveChannel(param));
    }

    @ApiOperation(value = "生成增长渠道码")
    @RequestMapping(value = "/channelQrCode", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject channelQrCode(HttpServletRequest request, @RequestBody GrowthQrCodeParam param) {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        if (param == null) {
            param = new GrowthQrCodeParam();
        }
        MtGrowthChannel channel = growthService.getChannelById(param.getChannelId());
        if (channel == null || !staff.getMerchantId().equals(channel.getMerchantId())) {
            return getFailureResult(201, "渠道不存在或无操作权限");
        }
        if (staff.getStoreId() != null && staff.getStoreId() > 0 && channel.getStoreId() != null && channel.getStoreId() > 0 && !staff.getStoreId().equals(channel.getStoreId())) {
            return getFailureResult(201, "您没有操作权限");
        }
        Integer activityId = param.getActivityId() != null && param.getActivityId() > 0 ? param.getActivityId() : channel.getActivityId();
        String page = param.getPage() == null || param.getPage().isEmpty() ? "pages/growth/index" : param.getPage();
        String spm = activityId + "." + channel.getCode() + ".0";
        String query = "activityId=" + activityId + "&channelCode=" + channel.getCode() + "&scene=" + channel.getType() + "&spm=" + spm;
        String host = request.getScheme() + "://" + request.getServerName() + (request.getServerPort() > 0 ? ":" + request.getServerPort() : "");
        String urlLink = host + "/food/#/" + page + "?" + query;

        // 构建小程序码的 scene 参数（微信小程序限制 scene 最大32个字符）
        String wxScene = "a=" + activityId + "&c=" + channel.getCode();

        // 当前项目未集成微信小程序 SDK (cn.binarywang.wx.miniapp)，
        // 无法直接调用 WxMaService.getQrcodeService().createWxaCodeUnlimitBytes() 生成小程序码。
        // 返回完整的 URL 信息，前端可使用第三方 QR 码库将 urlLink 生成二维码图片。
        // 如需生成真实微信小程序码，请配置 WxMaService 并集成 weixin-java-miniapp 依赖。

        GrowthChannelQrCodeDto dto = new GrowthChannelQrCodeDto();
        dto.setChannelName(channel.getName());
        dto.setChannelCode(channel.getCode());
        dto.setPath(page);
        dto.setQuery(query);
        dto.setUrlLink(urlLink);
        dto.setMiniProgramUrl(page + "?" + query);
        dto.setPosterQrUrl(urlLink);
        dto.setQrCodeUrl(urlLink);

        Map<String, Object> extra = new HashMap<>();
        extra.put("wxScene", wxScene);
        extra.put("wxPage", page);
        extra.put("notice", "当前未配置微信小程序SDK，无法直接生成小程序码。请集成 weixin-java-miniapp 依赖并配置 WxMaService 后，调用 wxMaService.getQrcodeService().createWxaCodeUnlimitBytes(scene, page) 生成真实小程序码图片。");

        Map<String, Object> result = new HashMap<>();
        result.put("data", dto);
        result.put("extra", extra);
        return getSuccessResult(result);
    }

    @ApiOperation(value = "获取增长数据看板")
    @RequestMapping(value = "/dashboard", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject dashboard(HttpServletRequest request, @RequestBody GrowthDashboardParam param) {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        param.setMerchantId(staff.getMerchantId());
        if (staff.getStoreId() != null && staff.getStoreId() > 0) {
            param.setStoreId(staff.getStoreId());
        }
        return getSuccessResult(growthService.getDashboard(param));
    }

    @ApiOperation(value = "获取增长奖励列表")
    @RequestMapping(value = "/rewardList", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject rewardList(HttpServletRequest request, @RequestBody GrowthRewardPageParam param) {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        fillStaffScope(staff, param);
        PaginationResponse<MtGrowthReward> page = growthService.queryRewardList(param);
        Map<String, Object> result = buildPageResult(page);
        result.put("rewardStatusList", GrowthRewardStatusEnum.getStatusList());
        return getSuccessResult(result);
    }

    @ApiOperation(value = "增长奖励风控审核")
    @RequestMapping(value = "/riskAudit", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject riskAudit(HttpServletRequest request, @RequestBody GrowthRiskAuditParam param) throws BusinessCheckException {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        return getSuccessResult(growthService.auditReward(param, staff.getRealName()));
    }

    @ApiOperation(value = "获取活动类型列表")
    @RequestMapping(value = "/activityTypes", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject activityTypes(HttpServletRequest request) {
        return getSuccessResult(GrowthActivityTypeEnum.getTypeList());
    }

    @ApiOperation(value = "获取集章卡列表")
    @RequestMapping(value = "/stampList", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject stampList(HttpServletRequest request, @RequestBody GrowthStampPageParam param) {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        param.setMerchantId(staff.getMerchantId());
        if (staff.getStoreId() != null && staff.getStoreId() > 0) {
            param.setStoreId(staff.getStoreId());
        }
        return getSuccessResult(buildPageResult(growthService.queryUserStamps(param)));
    }

    @ApiOperation(value = "获取风控日志列表")
    @RequestMapping(value = "/riskList", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject riskList(HttpServletRequest request, @RequestBody GrowthDashboardParam param) {
        MtStaff staff = getStaff(request);
        if (staff == null) {
            return getFailureResult(201, "您没有操作权限");
        }
        param.setMerchantId(staff.getMerchantId());
        if (staff.getStoreId() != null && staff.getStoreId() > 0) {
            param.setStoreId(staff.getStoreId());
        }
        return getSuccessResult(buildPageResult(growthService.queryRiskList(param)));
    }

    private MtStaff getStaff(HttpServletRequest request) {
        String merchantNo = request.getHeader("merchantNo") == null ? "" : request.getHeader("merchantNo");
        Integer merchantId = merchantService.getMerchantId(merchantNo);
        UserInfo userInfo = TokenUtil.getUserInfo();
        if (userInfo == null) {
            return null;
        }
        String mobile = userInfo.getMobile();
        if (mobile == null) {
            MtUser mtUser = memberService.queryMemberById(userInfo.getId());
            mobile = mtUser == null ? null : mtUser.getMobile();
        }
        if (mobile == null) {
            return null;
        }
        MtStaff staff = staffService.queryStaffByMobile(mobile);
        if (staff == null) {
            return null;
        }
        if (merchantId != null && merchantId > 0 && !merchantId.equals(staff.getMerchantId())) {
            return null;
        }
        return staff;
    }

    private void fillStaffScope(MtStaff staff, GrowthActivityPageParam param) {
        param.setMerchantId(staff.getMerchantId());
        if (staff.getStoreId() != null && staff.getStoreId() > 0) {
            param.setStoreId(staff.getStoreId());
        }
    }

    private void fillStaffScope(MtStaff staff, GrowthChannelPageParam param) {
        param.setMerchantId(staff.getMerchantId());
        if (staff.getStoreId() != null && staff.getStoreId() > 0) {
            param.setStoreId(staff.getStoreId());
        }
    }

    private void fillStaffScope(MtStaff staff, GrowthRewardPageParam param) {
        param.setMerchantId(staff.getMerchantId());
        if (staff.getStoreId() != null && staff.getStoreId() > 0) {
            param.setStoreId(staff.getStoreId());
        }
    }

    private Map<String, Object> buildPageResult(PaginationResponse page) {
        Map<String, Object> result = new HashMap<>();
        result.put("content", page.getContent());
        result.put("pageSize", page.getPageSize());
        result.put("pageNumber", page.getCurrentPage());
        result.put("totalRow", page.getTotalElements());
        result.put("totalPage", page.getTotalPages());
        return result;
    }
}
