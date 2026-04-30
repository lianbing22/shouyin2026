<template>
  <view class="reward-page">
    <view class="search-row">
      <input class="search-input" v-model="keyword" placeholder="会员手机号 / 活动名称" confirm-type="search" @confirm="loadList" />
      <button class="search-btn" type="warn" @click="loadList">搜索</button>
    </view>

    <view class="reward-list">
      <view class="reward-item" v-for="item in list" :key="item.id">
        <view class="item-head">
          <view class="title">{{ item.activityName || '增长奖励' }}</view>
          <view class="amount">{{ item.rewardAmount || item.amount || 0 }}</view>
        </view>
        <view class="line">
          <text>邀请人</text>
          <text>{{ item.inviterName || item.inviterMobile || '-' }}</text>
        </view>
        <view class="line">
          <text>新客</text>
          <text>{{ item.userName || item.mobile || '-' }}</text>
        </view>
        <view class="line">
          <text>奖励类型</text>
          <text>{{ rewardTypeText(item.rewardType) }}</text>
        </view>
        <view class="line">
          <text>发放时间</text>
          <text>{{ formatDateTime(item.createTime || item.payTime) || '-' }}</text>
        </view>
        <view class="status" :class="item.status == 'A' ? 'success' : 'pending'">{{ statusText(item.status) }}</view>
      </view>
      <view class="empty" v-if="!isLoading && list.length == 0">暂无奖励记录</view>
    </view>
  </view>
</template>

<script>
  import * as GrowthApi from '@/api/merchant/growth'

  export default {
    data() {
      return {
        keyword: '',
        page: 1,
        isLoading: false,
        list: []
      }
    },

    onShow() {
      this.loadList()
    },

    methods: {
      loadList() {
        this.isLoading = true
        GrowthApi.rewardList({ keyword: this.keyword, page: this.page }, { load: false })
          .then(result => {
            const data = result.data || {}
            const rows = data.content || data.records || data.list || data
            this.list = Array.isArray(rows) ? rows : []
            this.isLoading = false
          })
          .catch(() => {
            this.isLoading = false
          })
      },

      rewardTypeText(type) {
        const map = { COUPON: '优惠券', POINT: '积分', BALANCE: '余额' }
        return map[type] || type || '-'
      },

      formatDateTime(value) {
        if (!value) {
          return ''
        }
        if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}/.test(value)) {
          return value.slice(0, 16)
        }
        const timestamp = Number(value)
        const date = Number.isNaN(timestamp) ? new Date(String(value).replace(/-/g, '/')) : new Date(timestamp.toString().length === 10 ? timestamp * 1000 : timestamp)
        if (Number.isNaN(date.getTime())) {
          return String(value)
        }
        const pad = num => num < 10 ? `0${num}` : `${num}`
        return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
      },

      statusText(status) {
        const map = { A: '已发放', N: '待发放', C: '已取消' }
        return map[status] || status || '未知'
      }
    }
  }
</script>

<style lang="scss" scoped>
  .reward-page {
    min-height: 100vh;
    padding: 20rpx;
    background: #f6f7fb;
  }
  .search-row,
  .reward-item {
    background: #fff;
    border-radius: 8rpx;
    box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
  }
  .search-row {
    display: flex;
    align-items: center;
    padding: 18rpx;
    margin-bottom: 20rpx;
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
  .reward-item {
    position: relative;
    margin-bottom: 18rpx;
    padding: 22rpx;
  }
  .item-head,
  .line {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .item-head {
    margin-bottom: 18rpx;
  }
  .title {
    font-size: 30rpx;
    font-weight: bold;
    color: #20263a;
  }
  .amount {
    font-size: 34rpx;
    font-weight: bold;
    color: #ff5a66;
  }
  .line {
    min-height: 48rpx;
    font-size: 24rpx;
    color: #7b8190;
  }
  .line text:last-child {
    color: #30384a;
  }
  .status {
    position: absolute;
    right: 22rpx;
    bottom: 22rpx;
    height: 40rpx;
    line-height: 40rpx;
    padding: 0 14rpx;
    font-size: 22rpx;
    color: #fff;
    border-radius: 4rpx;
  }
  .success {
    background: #18b566;
  }
  .pending {
    background: #ff9900;
  }
  .empty {
    padding: 80rpx 0;
    text-align: center;
    color: #9aa0ad;
    font-size: 26rpx;
  }
</style>
