<template>
  <view class="risk-page">
    <view class="filter-row">
      <view class="filter-item" :class="{ active: currentLevel == item.value }" v-for="item in levelTabs" :key="item.value" @click="onSwitchLevel(item.value)">
        {{ item.name }}
      </view>
    </view>

    <view class="risk-list">
      <view class="risk-item" v-for="item in list" :key="item.id">
        <view class="item-head">
          <view class="user-info">
            <text class="user-id">用户ID: {{ item.userId || '-' }}</text>
            <text class="risk-type">{{ riskTypeText(item.riskType) }}</text>
          </view>
          <view class="level-tag" :class="levelClass(item.riskLevel)">{{ levelText(item.riskLevel) }}</view>
        </view>
        <view class="line">
          <text>关联活动</text>
          <text>{{ item.activityName || '-' }}</text>
        </view>
        <view class="line" v-if="item.orderNo">
          <text>关联订单</text>
          <text>{{ item.orderNo }}</text>
        </view>
        <view class="line">
          <text>创建时间</text>
          <text>{{ formatDateTime(item.createTime) }}</text>
        </view>
        <view class="line">
          <text>当前状态</text>
          <text>{{ statusText(item.status) }}</text>
        </view>
        <view class="line" v-if="item.handleReason">
          <text>处理原因</text>
          <text>{{ item.handleReason }}</text>
        </view>
        <view class="ops" v-if="item.status == 'P' || item.status == 'N'">
          <button class="op-btn approve-btn" size="mini" @click="onAudit(item, 'APPROVE')">通过</button>
          <button class="op-btn reject-btn" size="mini" @click="onReject(item)">拒绝</button>
        </view>
      </view>
      <view class="empty" v-if="!isLoading && list.length == 0">暂无风控记录</view>
    </view>

    <view class="load-more" v-if="isLoading" @click="loadMore">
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
        currentLevel: '',
        list: [],
        levelTabs: [
          { name: '全部', value: '' },
          { name: '低', value: 'LOW' },
          { name: '中', value: 'MEDIUM' },
          { name: '高', value: 'HIGH' }
        ]
      }
    },

    onShow() {
      this.page = 1
      this.list = []
      this.hasMore = true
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
      loadList() {
        if (this.isLoading) return Promise.resolve()
        this.isLoading = true
        return GrowthApi.riskList({ level: this.currentLevel, page: this.page, pageSize: this.pageSize }, { load: false })
          .then(result => {
            const data = result.data || {}
            const rows = data.content || data.records || data.list || data
            const arr = Array.isArray(rows) ? rows : []
            if (this.page === 1) {
              this.list = arr
            } else {
              this.list = this.list.concat(arr)
            }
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

      onSwitchLevel(level) {
        this.currentLevel = level
        this.page = 1
        this.list = []
        this.hasMore = true
        this.loadList()
      },

      onAudit(item, action) {
        uni.showModal({
          title: '确认审核',
          content: action === 'APPROVE' ? '确认通过该风控记录？' : '确认拒绝该风控记录？',
          success: (res) => {
            if (res.confirm) {
              GrowthApi.riskAudit({ id: item.id, action: action }, { load: true })
                .then(() => {
                  uni.showToast({ title: '审核成功', icon: 'success' })
                  this.page = 1
                  this.list = []
                  this.hasMore = true
                  this.loadList()
                })
                .catch(() => {
                  uni.showToast({ title: '操作失败', icon: 'none' })
                })
            }
          }
        })
      },

      onReject(item) {
        uni.showModal({
          title: '拒绝原因',
          editable: true,
          placeholderText: '请输入拒绝原因',
          success: (res) => {
            if (res.confirm) {
              const reason = res.content || ''
              if (!reason) {
                uni.showToast({ title: '请输入拒绝原因', icon: 'none' })
                return
              }
              GrowthApi.riskAudit({ id: item.id, action: 'REJECT', reason: reason }, { load: true })
                .then(() => {
                  uni.showToast({ title: '已拒绝', icon: 'success' })
                  this.page = 1
                  this.list = []
                  this.hasMore = true
                  this.loadList()
                })
                .catch(() => {
                  uni.showToast({ title: '操作失败', icon: 'none' })
                })
            }
          }
        })
      },

      riskTypeText(type) {
        const map = {
          DUPLICATE_REWARD: '重复奖励',
          DAILY_LIMIT: '每日上限',
          SELF_INVITE: '自邀请',
          ABNORMAL_IP: '异常IP',
          FREQUENT_OP: '频繁操作',
          FAKE_ORDER: '虚假订单'
        }
        return map[type] || type || '-'
      },

      levelText(level) {
        const map = { LOW: '低风险', MEDIUM: '中风险', HIGH: '高风险' }
        return map[level] || level || '未知'
      },

      levelClass(level) {
        if (level == 'HIGH') return 'high'
        if (level == 'MEDIUM') return 'medium'
        return 'low'
      },

      statusText(status) {
        const map = { P: '待审核', A: '已通过', R: '已拒绝', N: '未处理' }
        return map[status] || status || '未知'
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
  .risk-page {
    min-height: 100vh;
    padding: 20rpx;
    background: #f6f7fb;
  }
  .filter-row {
    display: flex;
    background: #fff;
    border-radius: 8rpx;
    box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
    padding: 4rpx;
    margin-bottom: 20rpx;
  }
  .filter-item {
    flex: 1;
    height: 58rpx;
    line-height: 58rpx;
    text-align: center;
    font-size: 24rpx;
    color: #555;
    background: #f2f3f5;
    border-radius: 6rpx;
    margin: 0 4rpx;
  }
  .filter-item.active {
    color: #fff;
    background: #ff5a66;
  }
  .risk-item {
    position: relative;
    background: #fff;
    border-radius: 8rpx;
    box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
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
  .user-info {
    flex: 1;
    display: flex;
    align-items: center;
  }
  .user-id {
    font-size: 28rpx;
    font-weight: bold;
    color: #20263a;
  }
  .risk-type {
    margin-left: 16rpx;
    font-size: 22rpx;
    color: #fff;
    background: #7b8190;
    padding: 4rpx 12rpx;
    border-radius: 4rpx;
  }
  .level-tag {
    flex: none;
    margin-left: 16rpx;
    height: 40rpx;
    line-height: 40rpx;
    padding: 0 14rpx;
    font-size: 22rpx;
    color: #fff;
    border-radius: 4rpx;
  }
  .level-tag.low {
    background: #18b566;
  }
  .level-tag.medium {
    background: #ff9900;
  }
  .level-tag.high {
    background: #ff4d4f;
  }
  .line {
    min-height: 48rpx;
    font-size: 24rpx;
    color: #7b8190;
  }
  .line text:last-child {
    color: #30384a;
  }
  .ops {
    display: flex;
    justify-content: flex-end;
    margin-top: 20rpx;
    padding-top: 16rpx;
    border-top: 1rpx solid #f0f2f6;
  }
  .op-btn {
    margin-left: 14rpx;
    padding: 0 24rpx;
    height: 56rpx;
    line-height: 56rpx;
    font-size: 24rpx;
    color: #fff;
    border-radius: 6rpx;
  }
  .approve-btn {
    background: #18b566;
  }
  .reject-btn {
    background: #ff4d4f;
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
