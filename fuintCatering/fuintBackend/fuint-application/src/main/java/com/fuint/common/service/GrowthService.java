package com.fuint.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fuint.common.dto.growth.GrowthDashboardDto;
import com.fuint.common.param.GrowthActivityPageParam;
import com.fuint.common.param.GrowthActivityParam;
import com.fuint.common.param.GrowthChannelPageParam;
import com.fuint.common.param.GrowthChannelParam;
import com.fuint.common.param.GrowthDashboardParam;
import com.fuint.common.param.GrowthEventParam;
import com.fuint.common.param.GrowthRewardPageParam;
import com.fuint.common.param.GrowthRiskAuditParam;
import com.fuint.common.param.GrowthStampPageParam;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.framework.pagination.PaginationResponse;
import com.fuint.repository.model.MtGrowthActivity;
import com.fuint.repository.model.MtGrowthChannel;
import com.fuint.repository.model.MtGrowthEvent;
import com.fuint.repository.model.MtGrowthReward;
import com.fuint.repository.model.MtGrowthRiskLog;
import com.fuint.repository.model.MtGrowthUserStamp;

import java.util.List;

public interface GrowthService extends IService<MtGrowthActivity> {

    PaginationResponse<MtGrowthActivity> queryActivityList(GrowthActivityPageParam param);

    MtGrowthActivity saveActivity(GrowthActivityParam param) throws BusinessCheckException;

    MtGrowthActivity updateActivityStatus(Integer id, String status) throws BusinessCheckException;

    MtGrowthActivity getActivityById(Integer id);

    PaginationResponse<MtGrowthChannel> queryChannelList(GrowthChannelPageParam param);

    MtGrowthChannel getChannelById(Integer id);

    MtGrowthChannel saveChannel(GrowthChannelParam param) throws BusinessCheckException;

    MtGrowthEvent recordEvent(GrowthEventParam param) throws BusinessCheckException;

    GrowthDashboardDto getDashboard(GrowthDashboardParam param);

    PaginationResponse<MtGrowthReward> queryRewardList(GrowthRewardPageParam param);

    MtGrowthReward auditReward(GrowthRiskAuditParam param, String operator) throws BusinessCheckException;

    List<MtGrowthActivity> findActiveActivities(String type, Integer merchantId, Integer storeId);

    PaginationResponse<MtGrowthRiskLog> queryRiskList(GrowthDashboardParam param);

    PaginationResponse<MtGrowthUserStamp> queryUserStamps(GrowthStampPageParam param);
}
