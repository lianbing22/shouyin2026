<template>
  <view class="growth-page">
    <view class="tools">
      <view class="filter-row">
        <view class="filter-item" :class="{ active: status == item.value }" v-for="item in statusTabs" :key="item.value" @click="onSwitchStatus(item.value)">
          {{ item.name }}
        </view>
      </view>
      <view class="search-row">
        <input class="search-input" v-model="keyword" placeholder="活动名称 / 渠道关键字" confirm-type="search" @confirm="loadList" />
        <button class="search-btn" type="warn" @click="loadList">搜索</button>
      </view>
    </view>

    <view class="quick-actions">
      <view class="quick-item" @click="onTargetDashboard">
        <text class="num">{{ summary.exposure || 0 }}</text>
        <text class="label">曝光</text>
      </view>
      <view class="quick-item" @click="onTargetReward">
        <text class="num">{{ summary.rewardCount || 0 }}</text>
        <text class="label">奖励</text>
      </view>
      <view class="quick-item" @click="onTargetChannel">
        <text class="num">{{ summary.channelCount || 0 }}</text>
        <text class="label">渠道</text>
      </view>
      <view class="quick-item" @click="onTargetRisk">
        <text class="num">{{ summary.riskCount || 0 }}</text>
        <text class="label">风控</text>
      </view>
      <view class="quick-item" @click="onTargetStamp">
        <text class="num">{{ summary.stampCount || 0 }}</text>
        <text class="label">集章</text>
      </view>
    </view>

    <view class="activity-list">
      <view class="activity-item" v-for="item in list" :key="item.id">
        <view class="item-head" @click="onEdit(item.id)">
          <view class="title">{{ item.name || item.title }}</view>
          <view class="status" :class="statusClass(item.status)">{{ statusText(item.status) }}</view>
        </view>
        <view class="metrics">
          <view class="metric">
            <text>{{ item.visitNum || item.views || 0 }}</text>
            <text>访问</text>
          </view>
          <view class="metric">
            <text>{{ item.shareNum || 0 }}</text>
            <text>分享</text>
          </view>
          <view class="metric">
            <text>{{ item.userNum || item.joinNum || 0 }}</text>
            <text>参与</text>
          </view>
          <view class="metric">
            <text>{{ item.orderNum || 0 }}</text>
            <text>订单</text>
          </view>
        </view>
        <view class="meta">
          <text>{{ item.channelName || '全部渠道' }}</text>
          <text>{{ activityTimeText(item) }}</text>
        </view>
        <view class="ops">
          <button class="op-btn" size="mini" @click="onEdit(item.id)">编辑</button>
          <button class="op-btn" size="mini" @click="onTargetDashboard(item.id)">数据</button>
          <button class="op-btn danger" size="mini" @click="onChangeStatus(item)">{{ item.status == 'A' ? '停用' : '启用' }}</button>
        </view>
      </view>
      <view class="empty" v-if="!isLoading && list.length == 0">暂无增长活动</view>
    </view>

    <view class="footer-fixed">
      <button class="add-btn" type="warn" @click="onAdd">新增活动</button>
    </view>
  </view>
</template>

<script>
  import * as GrowthApi from '@/api/merchant/growth'

  export default {
    data() {
      return {
        keyword: '',
        status: '',
        page: 1,
        isLoading: false,
        list: [],
        summary: {},
        statusTabs: [
          { name: '全部', value: '' },
          { name: '进行中', value: 'A' },
          { name: '未启用', value: 'N' },
          { name: '已结束', value: 'C' }
        ]
      }
    },

    onShow() {
      this.loadList()
    },

    methods: {
      loadList() {
        const app = this
        app.isLoading = true
        GrowthApi.activityList({ name: app.keyword, status: app.status, page: app.page }, { load: false })
          .then(result => {
            const data = result.data || {}
            const rows = data.content || data.records || data.list || data
            app.list = Array.isArray(rows) ? rows : []
            app.summary = data.summary || data.stat || {}
            app.isLoading = false
          })
          .catch(() => {
            app.isLoading = false
          })
      },

      onSwitchStatus(status) {
        this.status = status
        this.loadList()
      },

      statusText(status) {
        const map = { A: '进行中', N: '未启用', C: '已结束', D: '草稿' }
        return map[status] || status || '未知'
      },

      statusClass(status) {
        return status == 'A' ? 'active' : status == 'C' ? 'closed' : 'disabled'
      },

      activityTimeText(item = {}) {
        const start = this.formatDate(item.beginTime || item.startTime)
        const end = this.formatDate(item.endTime)
        if (start && end) {
          return `${start} 至 ${end}`
        }
        return start || end || '-'
      },

      formatDate(value) {
        if (!value) {
          return ''
        }
        if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}/.test(value)) {
          return value.slice(0, 10)
        }
        const timestamp = Number(value)
        const date = Number.isNaN(timestamp) ? new Date(String(value).replace(/-/g, '/')) : new Date(timestamp.toString().length === 10 ? timestamp * 1000 : timestamp)
        if (Number.isNaN(date.getTime())) {
          return String(value)
        }
        const pad = num => num < 10 ? `0${num}` : `${num}`
        return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
      },

      onChangeStatus(item) {
        const nextStatus = item.status == 'A' ? 'N' : 'A'
        GrowthApi.updateActivityStatus({ id: item.id, status: nextStatus })
          .then(() => {
            this.$success('状态已更新')
            this.loadList()
          })
      },

      onAdd() {
        this.$navTo('merchantPages/growth/edit')
      },

      onEdit(activityId) {
        this.$navTo('merchantPages/growth/edit', { activityId })
      },

      onTargetChannel() {
        this.$navTo('merchantPages/growth/channel')
      },

      onTargetDashboard(activityId) {
        const query = activityId ? { activityId } : {}
        this.$navTo('merchantPages/growth/dashboard', query)
      },

      onTargetReward() {
        this.$navTo('merchantPages/growth/reward')
      },

      onTargetRisk() {
        this.$navTo('merchantPages/growth/risk')
      },

      onTargetStamp() {
        this.$navTo('merchantPages/growth/stamp')
      }
    }
  }
</script>

<style lang="scss" scoped>
  .growth-page {
    min-height: 100vh;
    padding: 20rpx 20rpx 130rpx;
    background: #f6f7fb;
  }
  .tools,
  .quick-actions,
  .activity-item {
    background: #fff;
    border-radius: 8rpx;
    box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
  }
  .tools {
    padding: 20rpx;
  }
  .filter-row {
    display: flex;
    margin-bottom: 18rpx;
  }
  .filter-item {
    flex: 1;
    height: 58rpx;
    line-height: 58rpx;
    text-align: center;
    font-size: 24rpx;
    color: #555;
    background: #f2f3f5;
    border-right: 1rpx solid #fff;
  }
  .filter-item.active {
    color: #fff;
    background: #ff5a66;
  }
  .search-row {
    display: flex;
    align-items: center;
  }
  .search-input {
    flex: 1;
    height: 70rpx;
    padding: 0 22rpx;
    font-size: 26rpx;
    background: #f7f8fa;
    border: 1rpx solid #e6e8ef;
  }
  .search-btn {
    width: 150rpx;
    height: 70rpx;
    line-height: 70rpx;
    margin-left: 14rpx;
    font-size: 26rpx;
  }
  .quick-actions {
    display: flex;
    margin: 20rpx 0;
    padding: 24rpx 0;
  }
  .quick-item {
    flex: 1;
    text-align: center;
    border-right: 1rpx solid #edf0f5;
  }
  .quick-item:last-child {
    border-right: 0;
  }
  .num {
    display: block;
    font-size: 34rpx;
    font-weight: bold;
    color: #20263a;
  }
  .label {
    display: block;
    margin-top: 8rpx;
    font-size: 24rpx;
    color: #7b8190;
  }
  .activity-item {
    margin-bottom: 18rpx;
    padding: 22rpx;
  }
  .item-head,
  .meta,
  .ops {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .title {
    flex: 1;
    font-size: 30rpx;
    font-weight: bold;
    color: #20263a;
  }
  .status {
    min-width: 104rpx;
    height: 42rpx;
    line-height: 42rpx;
    text-align: center;
    font-size: 22rpx;
    color: #fff;
    border-radius: 4rpx;
  }
  .status.active {
    background: #18b566;
  }
  .status.closed {
    background: #909399;
  }
  .status.disabled {
    background: #ff9900;
  }
  .metrics {
    display: flex;
    margin: 22rpx 0;
    padding: 18rpx 0;
    background: #f8f9fc;
  }
  .metric {
    flex: 1;
    text-align: center;
    font-size: 22rpx;
    color: #8a91a1;
  }
  .metric text:first-child {
    display: block;
    margin-bottom: 6rpx;
    font-size: 28rpx;
    color: #20263a;
  }
  .meta {
    font-size: 23rpx;
    color: #8a91a1;
  }
  .ops {
    justify-content: flex-end;
    margin-top: 20rpx;
  }
  .op-btn {
    margin-left: 14rpx;
    color: #555;
    background: #f4f5f8;
  }
  .op-btn.danger {
    color: #ff4d4f;
  }
  .empty {
    padding: 80rpx 0;
    text-align: center;
    color: #9aa0ad;
    font-size: 26rpx;
  }
  .footer-fixed {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    padding: 18rpx 24rpx 28rpx;
    background: #fff;
    box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.06);
  }
  .add-btn {
    height: 82rpx;
    line-height: 82rpx;
    font-size: 28rpx;
  }
</style>
