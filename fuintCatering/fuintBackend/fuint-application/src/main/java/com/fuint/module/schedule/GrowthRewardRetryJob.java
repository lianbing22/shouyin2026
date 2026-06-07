package com.fuint.module.schedule;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fuint.common.enums.GrowthRewardStatusEnum;
import com.fuint.common.service.GrowthRewardService;
import com.fuint.common.util.RedisLock;
import com.fuint.common.util.SeqUtil;
import com.fuint.repository.mapper.MtGrowthRewardMapper;
import com.fuint.repository.model.MtGrowthReward;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * Growth reward retry scheduled job.
 * Scans failed reward records and retries them.
 *
 * Created by Growth Module
 */
@EnableScheduling
@Component("growthRewardRetryJob")
public class GrowthRewardRetryJob {

    private static final Logger logger = LoggerFactory.getLogger(GrowthRewardRetryJob.class);

    private static final int MAX_RETRY_COUNT = 3;

    @Autowired(required = false)
    private GrowthRewardService growthRewardService;

    @Autowired(required = false)
    private MtGrowthRewardMapper mtGrowthRewardMapper;

    @Autowired
    private RedisLock redisLock;

    @Autowired
    private Environment environment;

    @Scheduled(cron = "${growthReward.retry.job.time:0 0 * * * ?}")
    public void retryFailedRewards() {
        String lockKey = "lock:growthRewardRetryJob:retry";
        String requestId = SeqUtil.getUUID();
        try {
            if (redisLock.tryLock(lockKey, requestId, 300)) {
                String theSwitch = environment.getProperty("growthReward.retry.job.switch");
                if (theSwitch != null && "1".equals(theSwitch)) {
                    logger.info("GrowthRewardRetryJob start...");
                    doRetry();
                    logger.info("GrowthRewardRetryJob end.");
                }
            }
        } catch (Exception e) {
            logger.error("GrowthRewardRetryJob error", e);
        } finally {
            redisLock.unlock(lockKey, requestId);
        }
    }

    private void doRetry() {
        LambdaQueryWrapper<MtGrowthReward> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(MtGrowthReward::getRewardStatus, GrowthRewardStatusEnum.FAILED.getKey());
        wrapper.lt(MtGrowthReward::getRetryCount, MAX_RETRY_COUNT);
        // TODO: retry_count column needs to be added via growth_v4.sql migration:
        // ALTER TABLE mt_growth_reward ADD COLUMN RETRY_COUNT INT DEFAULT 0 COMMENT '重试次数' AFTER AUDIT_REASON;
        // For now, if the column doesn't exist yet, this query will fail gracefully.
        List<MtGrowthReward> failedRewards;
        try {
            failedRewards = mtGrowthRewardMapper.selectList(wrapper);
        } catch (Exception e) {
            logger.warn("GrowthRewardRetryJob: RETRY_COUNT column may not exist yet, skipping. Error: {}", e.getMessage());
            return;
        }

        if (failedRewards == null || failedRewards.isEmpty()) {
            return;
        }

        int processed = 0;
        for (MtGrowthReward reward : failedRewards) {
            try {
                // Increment retry count before attempting
                LambdaUpdateWrapper<MtGrowthReward> updateWrapper = Wrappers.lambdaUpdate();
                updateWrapper.eq(MtGrowthReward::getId, reward.getId())
                        .set(MtGrowthReward::getRetryCount, (reward.getRetryCount() != null ? reward.getRetryCount() : 0) + 1)
                        .set(MtGrowthReward::getUpdateTime, new Date());
                mtGrowthRewardMapper.update(null, updateWrapper);

                // Re-read latest state
                reward.setRetryCount((reward.getRetryCount() != null ? reward.getRetryCount() : 0) + 1);

                // Attempt to re-grant the reward
                growthRewardService.retryFailedReward(reward);
                processed++;
            } catch (Exception e) {
                logger.error("GrowthRewardRetryJob: retry failed for rewardId={}, error={}", reward.getId(), e.getMessage());
            }
        }
        logger.info("GrowthRewardRetryJob: processed {} failed rewards", processed);
    }
}
