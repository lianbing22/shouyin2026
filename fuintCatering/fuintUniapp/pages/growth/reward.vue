<template>
  <view class="reward-page">
    <!-- 顶部标题 -->
    <view class="reward-header">
      <view class="header-bg"></view>
      <view class="header-content">
        <text class="header-title">我的奖励</text>
        <text class="header-subtitle">活动福利不错过</text>
      </view>
    </view>

    <!-- 列表区域 -->
    <view class="reward-list" v-if="rewardList.length > 0 && !isLoading">
      <view class="reward-card" v-for="(item, index) in rewardList" :key="index" @click="goDetail(item)">
        <view class="card-top">
          <view class="card-activity">
            <text class="activity-name">{{ item.activityName || item.title || '活动奖励' }}</text>
          </view>
          <view class="card-status" :style="{ color: getStatusColor(item.status) }">
            {{ getStatusText(item.status) }}
          </view>
        </view>
        <view class="card-mid">
          <view class="reward-amount">
            <text class="amount-icon">{{ getRewardIcon(item) }}</text>
            <text class="amount-text">{{ getRewardText(item) }}</text>
          </view>
        </view>
        <view class="card-bottom">
          <text class="reward-time">{{ item.createTime || item.grantTime ? formatDate(item.createTime || item.grantTime, true) : '' }}</text>
        </view>
      </view>
    </view>

    <!-- 加载中 -->
    <view class="loading-wrap" v-if="isLoading">
      <text class="loading-text">加载中...</text>
    </view>

    <!-- 空状态 -->
    <view class="empty-wrap" v-if="!isLoading && rewardList.length === 0">
      <view class="empty-icon-wrap">
        <text class="empty-icon">🎁</text>
      </view>
      <text class="empty-title">暂无奖励记录</text>
      <text class="empty-desc">快去参与活动领取福利吧</text>
      <view class="empty-btn" @click="goGrowth">
        <text class="empty-btn-text">去看看</text>
      </view>
    </view>

    <!-- 加载更多 -->
    <view class="load-more" v-if="rewardList.length > 0 && !isLoading">
      <text class="load-more-text" v-if="hasMore">加载更多...</text>
      <text class="load-more-text" v-else>没有更多了</text>
    </view>
  </view>
</template>

<script>
import * as GrowthApi from '@/api/growth'
import { REWARD_STATUS_MAP, REWARD_STATUS_COLOR_MAP, formatRewardText, formatDate } from '@/utils/growth'

export default {
  data() {
    return {
      isLoading: true,
      rewardList: [],
      page: 1,
      pageSize: 10,
      hasMore: true
    }
  },
  onLoad() {
    this.loadRewardList()
  },
  onPullDownRefresh() {
    this.page = 1
    this.hasMore = true
    this.loadRewardList().finally(() => {
      uni.stopPullDownRefresh()
    })
  },
  onReachBottom() {
    if (this.hasMore && !this.isLoading) {
      this.page++
      this.loadRewardList()
    }
  },
  methods: {
    loadRewardList() {
      this.isLoading = this.page === 1
      return GrowthApi.rewardList({
        page: this.page,
        pageSize: this.pageSize
      }, { load: false })
        .then(res => {
          const data = res.data || {}
          const pageData = data.paginationResponse || data.page || data
          const newList = Array.isArray(data) ? data : (pageData.content || pageData.records || data.list || [])
          if (this.page === 1) {
            this.rewardList = newList
          } else {
            this.rewardList = this.rewardList.concat(newList)
          }
          // 判断是否还有更多
          const total = pageData.totalElements || pageData.total || 0
          this.hasMore = this.rewardList.length < total
        })
        .catch(() => {
          if (this.page === 1) {
            this.rewardList = []
          }
          this.hasMore = false
        })
        .finally(() => {
          this.isLoading = false
        })
    },
    getStatusText(status) {
      if (status === 'GRANTED' || status === 'granted') return '已发放'
      if (status === 'PENDING' || status === 'pending') return '待发放'
      if (status === 'AUDITING' || status === 'auditing') return '审核中'
      if (status === 'FAILED' || status === 'failed') return '发放失败'
      if (status === 'CANCELED' || status === 'canceled') return '已取消'
      if (status === 'REVOKED' || status === 'revoked') return '已撤销'
      return status || REWARD_STATUS_MAP[status] || '未知'
    },
    getStatusColor(status) {
      if (status === 'GRANTED' || status === 'granted') return '#2A9D8F'
      if (status === 'PENDING' || status === 'pending') return '#999999'
      if (status === 'AUDITING' || status === 'auditing') return '#F4A261'
      if (status === 'FAILED' || status === 'failed') return '#E76F51'
      if (status === 'CANCELED' || status === 'canceled') return '#CCCCCC'
      if (status === 'REVOKED' || status === 'revoked') return '#CCCCCC'
      return REWARD_STATUS_COLOR_MAP[status] || '#999999'
    },
    getRewardIcon(item) {
      if (item.rewardType === 'POINT' || item.point) return '🪙'
      if (item.rewardType === 'COUPON' || item.couponId || item.couponName) return '🎫'
      if (item.rewardType === 'BALANCE' || item.amount) return '💰'
      return '🎁'
    },
    getRewardText(item) {
      const text = formatRewardText(item)
      if (text) return text
      if (item.rewardName) return item.rewardName
      if (item.rewardContent) return item.rewardContent
      return '活动奖励'
    },
    formatDate(value, withTime) {
      return formatDate(value, withTime)
    },
    goDetail(item) {
      const activityId = item.activityId || item.id
      if (activityId) {
        uni.navigateTo({
          url: `/pages/growth/detail?activityId=${activityId}`
        })
      }
    },
    goGrowth() {
      uni.navigateTo({
        url: '/pages/growth/index'
      })
    }
  }
}
</script>

<style scoped>
.reward-page {
  min-height: 100vh;
  background: #FFF5F8;
}

.reward-header {
  position: relative;
  height: 260rpx;
  overflow: hidden;
}

.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #FF6B9D, #FF8A65);
}

.header-content {
  position: relative;
  z-index: 1;
  padding: 50rpx 40rpx;
  color: #fff;
}

.header-title {
  display: block;
  font-size: 40rpx;
  font-weight: bold;
}

.header-subtitle {
  display: block;
  font-size: 26rpx;
  opacity: 0.9;
  margin-top: 10rpx;
}

.reward-list {
  padding: 0 24rpx;
  margin-top: -20rpx;
  position: relative;
  z-index: 2;
}

.reward-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.activity-name {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.card-status {
  font-size: 24rpx;
  font-weight: 600;
}

.card-mid {
  margin-top: 16rpx;
}

.reward-amount {
  display: flex;
  align-items: center;
}

.amount-icon {
  font-size: 36rpx;
  margin-right: 12rpx;
}

.amount-text {
  font-size: 28rpx;
  color: #FF6B9D;
  font-weight: bold;
}

.card-bottom {
  margin-top: 12rpx;
  border-top: 1rpx solid #f5f5f5;
  padding-top: 12rpx;
}

.reward-time {
  font-size: 22rpx;
  color: #999;
}

.loading-wrap {
  text-align: center;
  padding: 60rpx 0;
}

.loading-text {
  font-size: 26rpx;
  color: #999;
}

.empty-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
}

.empty-icon-wrap {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  background: #FFE8EE;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
}

.empty-icon {
  font-size: 64rpx;
}

.empty-title {
  font-size: 30rpx;
  color: #333;
  font-weight: 600;
}

.empty-desc {
  font-size: 24rpx;
  color: #999;
  margin-top: 10rpx;
}

.empty-btn {
  margin-top: 30rpx;
  padding: 16rpx 48rpx;
  background: linear-gradient(135deg, #FF6B9D, #FF8FB5);
  border-radius: 40rpx;
}

.empty-btn-text {
  font-size: 26rpx;
  color: #fff;
}

.load-more {
  text-align: center;
  padding: 30rpx 0 40rpx;
}

.load-more-text {
  font-size: 24rpx;
  color: #999;
}
</style>
