<template>
  <view class="stamp-page">
    <!-- 活动筛选 -->
    <view class="filter-row">
      <picker class="picker" :range="activityList" range-key="name" @change="onActivityChange">
        <text class="picker-text">{{ currentActivityName || '全部活动' }}</text>
      </picker>
    </view>

    <!-- 统计卡片 -->
    <view class="stat-grid">
      <view class="stat-item">
        <text class="stat-value">{{ stat.totalUsers || 0 }}</text>
        <text class="stat-label">总集章人数</text>
      </view>
      <view class="stat-item">
        <text class="stat-value">{{ stat.avgStamps || 0 }}</text>
        <text class="stat-label">平均集章数</text>
      </view>
      <view class="stat-item">
        <text class="stat-value">{{ stat.totalRedeems || 0 }}</text>
        <text class="stat-label">总兑换次数</text>
      </view>
    </view>

    <!-- 用户集章列表 -->
    <view class="stamp-list">
      <view class="stamp-item" v-for="item in list" :key="item.id">
        <view class="item-head">
          <text class="user-info">{{ item.userName || item.mobile || ('用户' + (item.userId || '')) }}</text>
          <view class="status-tag" :class="item.status == 'A' ? 'valid' : 'expired'">
            {{ item.status == 'A' ? '有效' : '已过期' }}
          </view>
        </view>
        <!-- 进度条 -->
        <view class="progress-section">
          <view class="progress-label">
            <text>印章进度</text>
            <text>{{ item.currentStamps || 0 }} / {{ item.totalRequired || 8 }}</text>
          </view>
          <view class="progress-track">
            <view class="progress-fill" :style="{ width: getProgressPercent(item) + '%' }"></view>
          </view>
        </view>
        <view class="detail-row">
          <view class="detail-item">
            <text class="detail-value">{{ item.totalEarned || 0 }}</text>
            <text class="detail-label">总获得</text>
          </view>
          <view class="detail-item">
            <text class="detail-value">{{ item.totalRedeemed || 0 }}</text>
            <text class="detail-label">已兑换</text>
          </view>
          <view class="detail-item">
            <text class="detail-value">{{ formatDateTime(item.lastStampTime) || '-' }}</text>
            <text class="detail-label">最后集章</text>
          </view>
        </view>
      </view>
      <view class="empty" v-if="!isLoading && list.length == 0">暂无集章记录</view>
    </view>

    <view class="load-more" v-if="isLoading">
      <text>加载中...</text>
    </view>
    <view class="load-more" v-else-if="hasMore" @click="loadMore">
      <text>点击加载更多</text>
    </view>
  </view>
</template>

<script>
  import * as GrowthApi from '@/api/merchant/growth'

  export default {
    data() {
      return {
        isLoading: false,
        hasMore: true,
        page: 1,
        pageSize: 15,
        currentActivityId: '',
        activityList: [],
        list: [],
        stat: {}
      }
    },

    computed: {
      currentActivityName() {
        const item = this.activityList.find(a => a.id == this.currentActivityId)
        return item ? item.name : ''
      }
    },

    onLoad() {
      this.loadActivityList()
      this.loadList()
    },

    onPullDownRefresh() {
      this.page = 1
      this.list = []
      this.hasMore = true
      this.loadList().then(() => {
        uni.stopPullDownRefresh()
      })
    },

    methods: {
      loadActivityList() {
        GrowthApi.activityList({ type: 'STAMP', status: 'A', page: 1 }, { load: false })
          .then(result => {
            const data = result.data || {}
            const rows = data.content || data.records || data.list || data
            this.activityList = Array.isArray(rows) ? rows : []
          })
          .catch(() => {
            this.activityList = []
          })
      },

      loadList() {
        if (this.isLoading) return Promise.resolve()
        this.isLoading = true
        const params = { page: this.page, pageSize: this.pageSize }
        if (this.currentActivityId) {
          params.activityId = this.currentActivityId
        }
        return GrowthApi.stampList(params, { load: false })
          .then(result => {
            const data = result.data || {}
            const rows = data.content || data.records || data.list || data
            const arr = Array.isArray(rows) ? rows : []
            if (this.page === 1) {
              this.list = arr
            } else {
              this.list = this.list.concat(arr)
            }
            // 提取统计信息
            this.stat = data.stat || data.summary || this.stat
            this.hasMore = arr.length >= this.pageSize
            this.isLoading = false
          })
          .catch(() => {
            this.isLoading = false
          })
      },

      loadMore() {
        if (!this.hasMore || this.isLoading) return
        this.page++
        this.loadList()
      },

      onActivityChange(e) {
        const item = this.activityList[e.detail.value]
        this.currentActivityId = item ? item.id : ''
        this.page = 1
        this.list = []
        this.hasMore = true
        this.stat = {}
        this.loadList()
      },

      getProgressPercent(item) {
        const current = Number(item.currentStamps || 0)
        const total = Number(item.totalRequired || 8)
        if (total <= 0) return 0
        return Math.min(100, Math.round((current / total) * 100))
      },

      formatDateTime(value) {
        if (!value) return ''
        if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}/.test(value)) {
          return value.slice(0, 16)
        }
        const timestamp = Number(value)
        const date = Number.isNaN(timestamp) ? new Date(String(value).replace(/-/g, '/')) : new Date(timestamp.toString().length === 10 ? timestamp * 1000 : timestamp)
        if (Number.isNaN(date.getTime())) return String(value)
        const pad = num => num < 10 ? `0${num}` : `${num}`
        return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
      }
    }
  }
</script>

<style lang="scss" scoped>
  .stamp-page {
    min-height: 100vh;
    padding: 20rpx;
    background: #f6f7fb;
  }
  .filter-row {
    background: #fff;
    border-radius: 8rpx;
    box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
    padding: 18rpx 22rpx;
    margin-bottom: 20rpx;
  }
  .picker {
    height: 66rpx;
    line-height: 66rpx;
    font-size: 26rpx;
    color: #4a5160;
    background: #f7f8fa;
    border: 1rpx solid #e6e8ef;
    border-radius: 6rpx;
  }
  .picker-text {
    display: block;
    padding: 0 16rpx;
  }
  .stat-grid {
    display: flex;
    background: #fff;
    border-radius: 8rpx;
    box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
    padding: 24rpx 0;
    margin-bottom: 20rpx;
  }
  .stat-item {
    flex: 1;
    text-align: center;
    border-right: 1rpx solid #edf0f5;
  }
  .stat-item:last-child {
    border-right: 0;
  }
  .stat-value {
    display: block;
    font-size: 34rpx;
    font-weight: bold;
    color: #20263a;
  }
  .stat-label {
    display: block;
    margin-top: 8rpx;
    font-size: 24rpx;
    color: #7b8190;
  }
  .stamp-list {
    margin-top: 0;
  }
  .stamp-item {
    background: #fff;
    border-radius: 8rpx;
    box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
    margin-bottom: 18rpx;
    padding: 22rpx;
  }
  .item-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 18rpx;
  }
  .user-info {
    font-size: 30rpx;
    font-weight: bold;
    color: #20263a;
  }
  .status-tag {
    height: 40rpx;
    line-height: 40rpx;
    padding: 0 14rpx;
    font-size: 22rpx;
    color: #fff;
    border-radius: 4rpx;
  }
  .status-tag.valid {
    background: #18b566;
  }
  .status-tag.expired {
    background: #909399;
  }
  .progress-section {
    margin-bottom: 18rpx;
  }
  .progress-label {
    display: flex;
    justify-content: space-between;
    font-size: 24rpx;
    color: #7b8190;
    margin-bottom: 10rpx;
  }
  .progress-track {
    height: 16rpx;
    background: #edf0f5;
    border-radius: 8rpx;
    overflow: hidden;
  }
  .progress-fill {
    height: 100%;
    background: linear-gradient(90deg, #FF6B9D, #ff8a65);
    border-radius: 8rpx;
    transition: width 0.3s;
  }
  .detail-row {
    display: flex;
    padding-top: 16rpx;
    border-top: 1rpx solid #f0f2f6;
  }
  .detail-item {
    flex: 1;
    text-align: center;
  }
  .detail-value {
    display: block;
    font-size: 26rpx;
    color: #20263a;
  }
  .detail-label {
    display: block;
    margin-top: 6rpx;
    font-size: 22rpx;
    color: #7b8190;
  }
  .empty {
    padding: 80rpx 0;
    text-align: center;
    color: #9aa0ad;
    font-size: 26rpx;
  }
  .load-more {
    padding: 30rpx 0;
    text-align: center;
    color: #7b8190;
    font-size: 24rpx;
  }
</style>
