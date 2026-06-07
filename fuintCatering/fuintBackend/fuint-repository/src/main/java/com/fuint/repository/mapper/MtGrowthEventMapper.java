package com.fuint.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fuint.repository.model.MtGrowthEvent;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface MtGrowthEventMapper extends BaseMapper<MtGrowthEvent> {

    @Select("SELECT channel_code, COUNT(*) as event_count, COUNT(DISTINCT user_id) as user_count " +
            "FROM mt_growth_event WHERE merchant_id = #{merchantId} " +
            "AND (#{activityId} = 0 OR activity_id = #{activityId}) " +
            "AND event_time >= #{beginTime} AND event_time <= #{endTime} " +
            "GROUP BY channel_code")
    List<Map<String, Object>> countByChannel(@Param("merchantId") Integer merchantId,
        @Param("activityId") Integer activityId, @Param("beginTime") String beginTime, @Param("endTime") String endTime);
}
