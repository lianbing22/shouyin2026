package com.fuint.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fuint.repository.model.MtGrowthReward;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface MtGrowthRewardMapper extends BaseMapper<MtGrowthReward> {

    @Select("SELECT r.channel_code, COUNT(*) as reward_count, COUNT(DISTINCT r.order_id) as order_count, " +
            "SUM(r.point) as total_points, SUM(r.amount) as total_amount, SUM(r.order_amount) as order_amount " +
            "FROM mt_growth_reward r WHERE r.merchant_id = #{merchantId} " +
            "AND r.reward_status IN ('GRANTED', 'AUDITING') " +
            "AND (#{activityId} = 0 OR r.activity_id = #{activityId}) " +
            "AND r.create_time >= #{beginTime} AND r.create_time <= #{endTime} " +
            "GROUP BY r.channel_code")
    List<Map<String, Object>> rewardStatsByChannel(@Param("merchantId") Integer merchantId,
        @Param("activityId") Integer activityId, @Param("beginTime") String beginTime, @Param("endTime") String endTime);

    @Select("SELECT COALESCE(SUM(CASE WHEN point IS NOT NULL AND point > 0 THEN point * 0.01 ELSE 0 END), 0) + " +
            "COALESCE(SUM(CASE WHEN amount IS NOT NULL THEN amount ELSE 0 END), 0) as total_cost " +
            "FROM mt_growth_reward WHERE merchant_id = #{merchantId} " +
            "AND reward_status = 'GRANTED' " +
            "AND (#{activityId} = 0 OR activity_id = #{activityId}) " +
            "AND create_time >= #{beginTime} AND create_time <= #{endTime}")
    BigDecimal sumGrantedCost(@Param("merchantId") Integer merchantId,
        @Param("activityId") Integer activityId, @Param("beginTime") String beginTime, @Param("endTime") String endTime);
}
