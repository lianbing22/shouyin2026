package com.fuint.common.dto.growth;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class GrowthDashboardDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("活动总数")
    private Long activityCount;

    @ApiModelProperty("启用活动数")
    private Long activeActivityCount;

    @ApiModelProperty("渠道总数")
    private Long channelCount;

    @ApiModelProperty("事件总数")
    private Long eventCount;

    @ApiModelProperty("奖励总数")
    private Long rewardCount;

    @ApiModelProperty("待发放奖励数")
    private Long pendingRewardCount;

    @ApiModelProperty("已发放奖励数")
    private Long grantedRewardCount;

    @ApiModelProperty("风控日志数")
    private Long riskCount;

    @ApiModelProperty("转化漏斗")
    private List<FunnelStep> funnelList;

    @ApiModelProperty("渠道排行")
    private List<Map<String, Object>> channelRank;

    @ApiModelProperty("奖励总成本")
    private BigDecimal totalCost;

    @ApiModelProperty("ROI")
    private BigDecimal roi;

    @ApiModelProperty("核销率")
    private BigDecimal verifyRate;

    @Data
    public static class FunnelStep implements Serializable {
        private static final long serialVersionUID = 1L;

        @ApiModelProperty("步骤名称")
        private String name;

        @ApiModelProperty("数值")
        private Long value;
    }
}
