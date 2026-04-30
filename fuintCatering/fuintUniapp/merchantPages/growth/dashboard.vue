<template>
  <view class="dashboard-page">
    <view class="filter">
      <picker class="picker" mode="date" :value="query.beginTime" @change="onDateChange($event, 'beginTime')">
        <text>{{ query.beginTime || '开始日期' }}</text>
      </picker>
      <picker class="picker" mode="date" :value="query.endTime" @change="onDateChange($event, 'endTime')">
        <text>{{ query.endTime || '结束日期' }}</text>
      </picker>
      <button class="filter-btn" type="warn" @click="loadData">刷新</button>
    </view>

    <view class="kpi-grid">
      <view class="kpi-item" v-for="item in kpis" :key="item.key">
        <text class="value">{{ stat[item.key] || 0 }}</text>
        <text class="label">{{ item.name }}</text>
      </view>
    </view>

    <view class="section">
      <view class="section-title">活动转化</view>
      <view class="bar-item" v-for="item in funnel" :key="item.name">
        <view class="bar-head">
          <text>{{ item.name }}</text>
          <text>{{ item.value || 0 }}</text>
        </view>
        <view class="bar-bg">
          <view class="bar" :style="{ width: item.percent + '%' }"></view>
        </view>
      </view>
    </view>

    <view class="section">
      <view class="section-title">渠道表现</view>
      <view class="rank-row" v-for="(item, index) in channelRank" :key="index">
        <view class="rank-main">
          <text class="rank-no">{{ index + 1 }}</text>
          <text class="rank-name">{{ item.name || item.channelName }}</text>
        </view>
        <view class="rank-data">
          <text>{{ item.userNum || 0 }} 人</text>
          <text>{{ item.orderNum || 0 }} 单</text>
        </view>
      </view>
      <view class="empty" v-if="channelRank.length == 0">暂无渠道数据</view>
    </view>
  </view>
</template>

<script>
  import * as GrowthApi from '@/api/merchant/growth'

  export default {
    data() {
      return {
        query: { activityId: '', beginTime: '', endTime: '' },
        stat: {},
        channelRank: [],
        kpis: [
          { name: '活动总数', key: 'activityCount' },
          { name: '进行中', key: 'activeActivityCount' },
          { name: '渠道数', key: 'channelCount' },
          { name: '事件数', key: 'eventCount' },
          { name: '奖励数', key: 'rewardCount' },
          { name: '风控数', key: 'riskCount' },
          { name: '奖励成本', key: 'totalCost' },
          { name: '核销率', key: 'verifyRate' }
        ]
      }
    },

    computed: {
      funnel() {
        const funnelList = this.stat.funnelList || []
        if (funnelList.length > 0) {
          const max = Math.max(...funnelList.map(s => Number(s.value || 0)), 1)
          return funnelList.map(s => ({
            name: s.name,
            value: Number(s.value || 0),
            percent: this.percent(Number(s.value || 0), max)
          }))
        }
        const exposure = Number(this.stat.eventCount || 0)
        const visit = Number(this.stat.activeActivityCount || 0)
        const share = Number(this.stat.channelCount || 0)
        const user = Number(this.stat.rewardCount || 0)
        const order = Number(this.stat.grantedRewardCount || 0)
        const max = Math.max(exposure, visit, share, user, order, 1)
        return [
          { name: '曝光', value: exposure, percent: this.percent(exposure, max) },
          { name: '访问', value: visit, percent: this.percent(visit, max) },
          { name: '分享', value: share, percent: this.percent(share, max) },
          { name: '参与', value: user, percent: this.percent(user, max) },
          { name: '下单', value: order, percent: this.percent(order, max) }
        ]
      }
    },

    onLoad(options) {
      this.query.activityId = options.activityId || ''
      this.loadData()
    },

    methods: {
      loadData() {
        GrowthApi.dashboard(this.query)
          .then(result => {
            const data = result.data || {}
            this.stat = data.stat || data.summary || data
            this.channelRank = this.stat.channelRank || data.channelRank || data.channels || []
          })
      },

      onDateChange(e, field) {
        this.query[field] = e.detail.value
      },

      percent(value, max) {
        return Math.max(4, Math.round((Number(value || 0) / max) * 100))
      }
    }
  }
</script>

<style lang="scss" scoped>
  .dashboard-page {
    min-height: 100vh;
    padding: 20rpx;
    background: #f6f7fb;
  }
  .filter,
  .kpi-grid,
  .section {
    background: #fff;
    border-radius: 8rpx;
    box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
  }
  .filter {
    display: flex;
    align-items: center;
    padding: 18rpx;
  }
  .picker {
    flex: 1;
    height: 66rpx;
    line-height: 66rpx;
    margin-right: 12rpx;
    text-align: center;
    font-size: 24rpx;
    color: #4a5160;
    background: #f7f8fa;
  }
  .filter-btn {
    width: 130rpx;
    height: 66rpx;
    line-height: 66rpx;
    font-size: 24rpx;
  }
  .kpi-grid {
    display: flex;
    flex-wrap: wrap;
    margin: 20rpx 0;
    padding: 12rpx 0;
  }
  .kpi-item {
    width: 33.33%;
    padding: 20rpx 0;
    text-align: center;
  }
  .value {
    display: block;
    font-size: 34rpx;
    font-weight: bold;
    color: #20263a;
  }
  .label {
    display: block;
    margin-top: 8rpx;
    font-size: 23rpx;
    color: #7b8190;
  }
  .section {
    margin-bottom: 20rpx;
    padding: 10rpx 24rpx 24rpx;
  }
  .section-title {
    height: 72rpx;
    line-height: 72rpx;
    font-size: 28rpx;
    font-weight: bold;
    color: #20263a;
  }
  .bar-item {
    margin-bottom: 22rpx;
  }
  .bar-head,
  .rank-row,
  .rank-main,
  .rank-data {
    display: flex;
    align-items: center;
  }
  .bar-head,
  .rank-row {
    justify-content: space-between;
  }
  .bar-head {
    margin-bottom: 10rpx;
    font-size: 24rpx;
    color: #4a5160;
  }
  .bar-bg {
    height: 18rpx;
    overflow: hidden;
    background: #edf0f5;
  }
  .bar {
    height: 18rpx;
    background: #ff5a66;
  }
  .rank-row {
    min-height: 78rpx;
    border-bottom: 1rpx solid #f0f2f6;
  }
  .rank-no {
    width: 44rpx;
    height: 44rpx;
    line-height: 44rpx;
    margin-right: 16rpx;
    text-align: center;
    color: #fff;
    font-size: 22rpx;
    background: #ff5a66;
  }
  .rank-name {
    font-size: 26rpx;
    color: #20263a;
  }
  .rank-data {
    font-size: 23rpx;
    color: #8a91a1;
  }
  .rank-data text {
    margin-left: 18rpx;
  }
  .empty {
    padding: 50rpx 0;
    text-align: center;
    color: #9aa0ad;
    font-size: 26rpx;
  }
</style>
