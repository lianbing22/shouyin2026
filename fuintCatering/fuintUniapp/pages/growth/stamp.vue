<template>
  <view class="stamp-page">
    <view class="stamp-header">
      <view class="header-bg"></view>
      <view class="header-content">
        <text class="title">{{ stamp.activityName || '集章换饮' }}</text>
        <text class="subtitle">已集 {{ stamp.currentStamps || 0 }} / {{ stamp.totalRequired || 8 }} 杯</text>
      </view>
    </view>

    <view class="stamp-grid">
      <view v-for="i in (stamp.totalRequired || 8)" :key="i"
            class="stamp-dot" :class="i <= (stamp.currentStamps || 0) ? 'earned' : 'empty'">
        <text class="stamp-text">{{ i <= (stamp.currentStamps || 0) ? '✓' : i }}</text>
      </view>
    </view>

    <view class="stamp-progress-wrap">
      <view class="progress-bar">
        <view class="progress-fill" :style="{ width: progressPercent + '%' }"></view>
      </view>
      <text class="progress-text">{{ progressPercent }}%</text>
    </view>

    <button class="redeem-btn"
            :disabled="(stamp.currentStamps || 0) < (stamp.totalRequired || 8)"
            @click="onRedeem">
      {{ (stamp.currentStamps || 0) >= (stamp.totalRequired || 8) ? '兑换奖励' : `还差 ${(stamp.totalRequired || 8) - (stamp.currentStamps || 0)} 杯` }}
    </button>

    <view class="stamp-info" v-if="stamp.totalEarned > 0">
      <text class="info-row">累计集章：{{ stamp.totalEarned }} 杯</text>
      <text class="info-row">已兑换：{{ stamp.totalRedeemed || 0 }} 次</text>
    </view>
  </view>
</template>

<script>
import * as GrowthApi from '@/api/growth'

export default {
  data() {
    return {
      activityId: null,
      stamp: {
        currentStamps: 0,
        totalRequired: 8,
        totalEarned: 0,
        totalRedeemed: 0,
        activityName: ''
      }
    }
  },
  computed: {
    progressPercent() {
      const current = this.stamp.currentStamps || 0
      const total = this.stamp.totalRequired || 8
      if (total <= 0) return 0
      return Math.min(100, Math.round((current / total) * 100))
    }
  },
  onLoad(options) {
    this.activityId = options.activityId || uni.getStorageSync('activityId')
    this.loadData()
  },
  methods: {
    loadData() {
      if (!this.activityId) return
      GrowthApi.stampCard({ activityId: this.activityId }).then(res => {
        if (res.data) {
          this.stamp = { ...this.stamp, ...res.data }
        }
      }).catch(() => {
        // 集章卡数据加载失败
      })
    },
    onRedeem() {
      if ((this.stamp.currentStamps || 0) < (this.stamp.totalRequired || 8)) return
      uni.showModal({
        title: '确认兑换',
        content: `确认使用 ${this.stamp.totalRequired} 个章兑换奖励？`,
        success: (res) => {
          if (res.confirm) {
            GrowthApi.redeemStamp({ activityId: this.activityId }).then(() => {
              uni.showToast({ title: '兑换成功', icon: 'success' })
              this.loadData()
            }).catch(err => {
              uni.showToast({ title: err.message || '兑换失败', icon: 'none' })
            })
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.stamp-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 120rpx;
}

.stamp-header {
  position: relative;
  height: 280rpx;
  overflow: hidden;
}

.header-bg {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: linear-gradient(135deg, #FF6B9D, #FF8A65);
}

.header-content {
  position: relative;
  z-index: 1;
  padding: 60rpx 40rpx;
  color: #fff;
}

.title {
  display: block;
  font-size: 40rpx;
  font-weight: bold;
  margin-bottom: 16rpx;
}

.subtitle {
  display: block;
  font-size: 28rpx;
  opacity: 0.9;
}

.stamp-grid {
  display: flex;
  flex-wrap: wrap;
  padding: 30rpx;
  background: #fff;
  margin: -40rpx 24rpx 24rpx;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.08);
}

.stamp-dot {
  width: calc(25% - 16rpx);
  height: 120rpx;
  margin: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 16rpx;
  font-size: 28rpx;
  transition: all 0.3s;
}

.stamp-dot.earned {
  background: linear-gradient(135deg, #FF6B9D, #FF8A65);
  color: #fff;
}

.stamp-dot.empty {
  background: #f0f0f0;
  color: #ccc;
}

.stamp-text {
  font-size: 32rpx;
  font-weight: bold;
}

.stamp-progress-wrap {
  display: flex;
  align-items: center;
  padding: 24rpx 30rpx;
  background: #fff;
  margin: 0 24rpx 24rpx;
  border-radius: 16rpx;
}

.progress-bar {
  flex: 1;
  height: 16rpx;
  background: #f0f0f0;
  border-radius: 8rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #FF6B9D, #FF8A65);
  border-radius: 8rpx;
  transition: width 0.5s;
}

.progress-text {
  margin-left: 16rpx;
  font-size: 26rpx;
  color: #999;
  min-width: 80rpx;
  text-align: right;
}

.redeem-btn {
  margin: 24rpx;
  height: 88rpx;
  line-height: 88rpx;
  background: linear-gradient(135deg, #FF6B9D, #FF8A65);
  color: #fff;
  border-radius: 44rpx;
  font-size: 32rpx;
  font-weight: bold;
  border: none;
}

.redeem-btn[disabled] {
  background: #ddd;
  color: #999;
}

.stamp-info {
  margin: 0 24rpx;
  padding: 24rpx 30rpx;
  background: #fff;
  border-radius: 16rpx;
}

.info-row {
  display: block;
  font-size: 26rpx;
  color: #666;
  line-height: 48rpx;
}
</style>
