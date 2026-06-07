<template>
  <view class="birthday-page">
    <!-- 顶部 -->
    <view class="birthday-header">
      <view class="header-bg"></view>
      <view class="header-content">
        <text class="cake-icon">🎂</text>
        <text class="header-title">生日专属福利</text>
        <text class="header-subtitle">生日的你值得最好的宠爱</text>
      </view>
    </view>

    <!-- 未设置生日 -->
    <view class="no-birthday" v-if="!hasBirthday">
      <view class="no-birthday-icon">
        <text class="emoji">📋</text>
      </view>
      <text class="no-birthday-title">还没有设置生日</text>
      <text class="no-birthday-desc">设置生日后，即可在生日当天领取专属福利</text>
      <view class="set-btn" @click="goSetting">
        <text class="set-btn-text">去设置生日</text>
      </view>
    </view>

    <!-- 已设置生日 -->
    <view class="birthday-content" v-if="hasBirthday">
      <!-- 生日倒计时 -->
      <view class="countdown-card">
        <view class="countdown-label">距离下次生日还有</view>
        <view class="countdown-num">
          <view class="num-item">
            <text class="num-value">{{ countdownDays }}</text>
            <text class="num-unit">天</text>
          </view>
          <view class="num-item">
            <text class="num-value">{{ countdownHours }}</text>
            <text class="num-unit">时</text>
          </view>
          <view class="num-item">
            <text class="num-value">{{ countdownMinutes }}</text>
            <text class="num-unit">分</text>
          </view>
        </view>
        <view class="birthday-date">
          <text class="date-icon">🎈</text>
          <text class="date-text">生日：{{ birthdayText }}</text>
        </view>
      </view>

      <!-- 生日活动列表 -->
      <view class="section-head">
        <view class="section-title">生日专属活动</view>
        <view class="section-subtitle">专属于你的甜蜜惊喜</view>
      </view>

      <view class="activity-list" v-if="activityList.length > 0 && !isLoading">
        <view class="activity-card" v-for="(item, index) in activityList" :key="index" @click="goDetail(item)">
          <view class="card-left">
            <view class="card-tag">生日</view>
            <view class="card-title">{{ item.title || item.name || '生日活动' }}</view>
            <view class="card-desc">{{ item.description || item.subTitle || item.remark || '完成活动任务领取生日福利' }}</view>
          </view>
          <view class="card-action">去领取</view>
        </view>
      </view>

      <!-- 空状态 -->
      <view class="empty-wrap" v-if="!isLoading && activityList.length === 0">
        <text class="empty-icon">🎀</text>
        <text class="empty-text">暂无生日活动</text>
        <text class="empty-sub">活动筹备中，敬请期待~</text>
      </view>
    </view>

    <!-- 加载中 -->
    <view class="loading-wrap" v-if="isLoading">
      <text class="loading-text">加载中...</text>
    </view>
  </view>
</template>

<script>
import * as GrowthApi from '@/api/growth'
import { formatDate } from '@/utils/growth'

export default {
  data() {
    return {
      isLoading: true,
      hasBirthday: false,
      birthday: '',
      birthdayText: '',
      activityList: [],
      countdownDays: 0,
      countdownHours: 0,
      countdownMinutes: 0,
      countdownTimer: null
    }
  },
  onLoad() {
    this.loadUserData()
  },
  onUnload() {
    if (this.countdownTimer) {
      clearInterval(this.countdownTimer)
    }
  },
  methods: {
    loadUserData() {
      this.isLoading = true
      // 获取用户信息来检查生日
      const userInfo = uni.getStorageSync('userInfo')
      if (userInfo && userInfo.birthday) {
        this.hasBirthday = true
        this.birthday = userInfo.birthday
        this.birthdayText = formatDate(userInfo.birthday)
        this.calculateCountdown()
        this.loadBirthdayActivities()
      } else {
        // 通过API获取用户信息
        this.$api && this.$api.user && this.$api.user.info().then(res => {
          const info = res.data && res.data.userInfo
          if (info && info.birthday) {
            this.hasBirthday = true
            this.birthday = info.birthday
            this.birthdayText = formatDate(info.birthday)
            this.calculateCountdown()
            this.loadBirthdayActivities()
          } else {
            this.isLoading = false
          }
        }).catch(() => {
          this.isLoading = false
        })
        this.isLoading = false
      }
    },
    calculateCountdown() {
      const update = () => {
        const now = new Date()
        const birthdayStr = this.birthday
        if (!birthdayStr) return

        // 解析生日月日
        let birthdayDate
        if (/^\d{4}-\d{2}-\d{2}/.test(birthdayStr)) {
          const parts = birthdayStr.split('-')
          birthdayDate = new Date(now.getFullYear(), parseInt(parts[1]) - 1, parseInt(parts[2]))
        } else {
          birthdayDate = new Date(birthdayStr)
        }

        if (isNaN(birthdayDate.getTime())) return

        // 如果今年的生日已过，算明年的
        if (birthdayDate.getTime() < now.getTime()) {
          birthdayDate = new Date(now.getFullYear() + 1, birthdayDate.getMonth(), birthdayDate.getDate())
        }

        const diff = birthdayDate.getTime() - now.getTime()
        if (diff <= 0) {
          this.countdownDays = 0
          this.countdownHours = 0
          this.countdownMinutes = 0
          return
        }

        this.countdownDays = Math.floor(diff / (1000 * 60 * 60 * 24))
        this.countdownHours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))
        this.countdownMinutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
      }

      update()
      // 每分钟更新一次
      this.countdownTimer = setInterval(update, 60000)
    },
    loadBirthdayActivities() {
      GrowthApi.activityList({
        type: 'BIRTHDAY',
        page: 1,
        pageSize: 20
      }, { load: false })
        .then(res => {
          const data = res.data || {}
          const page = data.paginationResponse || data.page || data
          this.activityList = Array.isArray(data) ? data : (page.content || page.records || data.list || [])
        })
        .catch(() => {
          this.activityList = []
        })
        .finally(() => {
          this.isLoading = false
        })
    },
    goDetail(item) {
      const activityId = item.activityId || item.id
      if (activityId) {
        uni.navigateTo({
          url: `/pages/growth/detail?activityId=${activityId}`
        })
      }
    },
    goSetting() {
      uni.navigateTo({
        url: '/pages/user/setting'
      })
    }
  }
}
</script>

<style scoped>
.birthday-page {
  min-height: 100vh;
  background: #FFF5F8;
}

.birthday-header {
  position: relative;
  height: 320rpx;
  overflow: hidden;
}

.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #FF6B9D, #FFB8D0, #FFD1E0);
}

.header-content {
  position: relative;
  z-index: 1;
  padding: 40rpx;
  text-align: center;
  color: #fff;
}

.cake-icon {
  display: block;
  font-size: 72rpx;
  margin-bottom: 16rpx;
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

/* 未设置生日 */
.no-birthday {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 40rpx;
}

.no-birthday-icon {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  background: #FFE8EE;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
}

.no-birthday .emoji {
  font-size: 56rpx;
}

.no-birthday-title {
  font-size: 32rpx;
  color: #333;
  font-weight: 600;
}

.no-birthday-desc {
  font-size: 26rpx;
  color: #999;
  margin-top: 10rpx;
  text-align: center;
  line-height: 1.6;
}

.set-btn {
  margin-top: 40rpx;
  padding: 20rpx 60rpx;
  background: linear-gradient(135deg, #FF6B9D, #FF8FB5);
  border-radius: 44rpx;
}

.set-btn-text {
  font-size: 28rpx;
  color: #fff;
  font-weight: 600;
}

/* 倒计时卡片 */
.countdown-card {
  margin: -30rpx 24rpx 24rpx;
  padding: 36rpx;
  background: #fff;
  border-radius: 16rpx;
  box-shadow: 0 4rpx 20rpx rgba(255,107,157,0.1);
  position: relative;
  z-index: 2;
  text-align: center;
}

.countdown-label {
  font-size: 26rpx;
  color: #999;
}

.countdown-num {
  display: flex;
  justify-content: center;
  gap: 24rpx;
  margin-top: 20rpx;
}

.num-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: #FFF5F8;
  border-radius: 12rpx;
  padding: 16rpx 28rpx;
  min-width: 100rpx;
}

.num-value {
  font-size: 44rpx;
  font-weight: bold;
  color: #FF6B9D;
  line-height: 1.2;
}

.num-unit {
  font-size: 22rpx;
  color: #999;
  margin-top: 4rpx;
}

.birthday-date {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 24rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #f5f5f5;
}

.date-icon {
  font-size: 28rpx;
  margin-right: 8rpx;
}

.date-text {
  font-size: 26rpx;
  color: #666;
}

/* 活动列表 */
.section-head {
  padding: 20rpx 24rpx 10rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.section-subtitle {
  font-size: 24rpx;
  color: #999;
  margin-top: 6rpx;
}

.activity-list {
  padding: 0 24rpx;
}

.activity-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx;
  margin-bottom: 16rpx;
  background: #fff;
  border-radius: 12rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.04);
}

.card-left {
  flex: 1;
  min-width: 0;
}

.card-tag {
  display: inline-flex;
  padding: 4rpx 14rpx;
  background: #FFE8EE;
  color: #FF6B9D;
  font-size: 22rpx;
  border-radius: 20rpx;
}

.card-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  margin-top: 10rpx;
}

.card-desc {
  font-size: 24rpx;
  color: #999;
  margin-top: 6rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-action {
  flex: none;
  margin-left: 20rpx;
  padding: 12rpx 24rpx;
  background: #FF6B9D;
  color: #fff;
  font-size: 24rpx;
  border-radius: 30rpx;
}

/* 空状态 */
.empty-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 0;
}

.empty-icon {
  font-size: 56rpx;
  margin-bottom: 16rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #333;
}

.empty-sub {
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
}

/* 加载中 */
.loading-wrap {
  text-align: center;
  padding: 60rpx 0;
}

.loading-text {
  font-size: 26rpx;
  color: #999;
}
</style>
