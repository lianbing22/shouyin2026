<template>
  <view class="reward-page">
    <mescroll-body ref="mescrollRef" :sticky="true" @init="mescrollInit" :down="{ use: false }" :up="upOption" @up="upCallback">
      <view class="search-row">
        <input class="search-input" v-model="keyword" placeholder="会员手机号 / 活动名称" confirm-type="search" @confirm="onSearch" />
        <button class="search-btn" type="warn" @click="onSearch">搜索</button>
      </view>

      <view class="filter-row">
        <view class="filter-item" :class="{ active: currentStatus == item.value }" v-for="item in statusTabs" :key="item.value" @click="onSwitchStatus(item.value)">
          {{ item.name }}
        </view>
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
          <view class="status" :class="statusClass(item.status)">{{ statusText(item.status) }}</view>
        </view>
        <view class="empty" v-if="!isLoading && list.length == 0">暂无奖励记录</view>
      </view>
    </mescroll-body>
  </view>
</template>

<script>
  import MescrollBody from '@/components/mescroll-uni/mescroll-body.vue'
  import MescrollMixin from '@/components/mescroll-uni/mescroll-mixins'
  import * as GrowthApi from '@/api/merchant/growth'
  import { getEmptyPaginateObj, getMoreListData } from '@/utils/app'

  const pageSize = 15

  export default {
    components: {
      MescrollBody
    },
    mixins: [MescrollMixin],
    data() {
      return {
        keyword: '',
        currentStatus: '',
        isLoading: false,
        list: [],
        upOption: {
          auto: true,
          page: { size: pageSize },
          noMoreSize: 3,
          empty: {
            use: false
          }
        },
        statusTabs: [
          { name: '全部', value: '' },
          { name: '待审核', value: 'P' },
          { name: '已发放', value: 'A' },
          { name: '已撤销', value: 'C' }
        ]
      }
    },

    methods: {
      upCallback(page) {
        this.getRewardList(page.num)
          .then(result => {
            const data = result.data || {}
            const pageData = data.paginationResponse || data.page || data
            const curPageLen = (pageData.content || []).length
            const totalSize = pageData.totalElements || 0
            this.mescroll.endBySize(curPageLen, totalSize)
          })
          .catch(() => {
            this.mescroll.endErr()
          })
      },

      getRewardList(pageNo = 1) {
        return new Promise((resolve, reject) => {
          this.isLoading = true
          GrowthApi.rewardList({ keyword: this.keyword, status: this.currentStatus, page: pageNo, pageSize: pageSize }, { load: false })
            .then(result => {
              const data = result.data || {}
              const pageData = data.paginationResponse || data.page || data
              const newList = Array.isArray(data) ? { content: data, totalElements: data.length } : pageData
              this.list = getMoreListData(newList, this.list, pageNo)
              this.isLoading = false
              resolve(result)
            })
            .catch(() => {
              this.isLoading = false
              reject()
            })
        })
      },

      onSearch() {
        this.list = []
        this.mescroll.resetUpScroll()
      },

      onSwitchStatus(status) {
        this.currentStatus = status
        this.list = []
        this.mescroll.resetUpScroll()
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
        const map = { A: '已发放', P: '待审核', N: '待发放', C: '已撤销' }
        return map[status] || status || '未知'
      },

      statusClass(status) {
        if (status == 'A') return 'success'
        if (status == 'P' || status == 'N') return 'pending'
        return 'revoked'
      }
    }
  }
</script>

<style lang="scss" scoped>
  .reward-page {
    min-height: 100vh;
    background: #f6f7fb;
  }
  .search-row,
  .filter-row,
  .reward-item {
    background: #fff;
    border-radius: 8rpx;
    box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
  }
  .search-row {
    display: flex;
    align-items: center;
    padding: 18rpx;
    margin: 20rpx 20rpx 0;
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
  .filter-row {
    display: flex;
    margin: 20rpx 20rpx 0;
    padding: 4rpx;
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
  .reward-list {
    padding: 20rpx;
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
  .revoked {
    background: #909399;
  }
  .empty {
    padding: 80rpx 0;
    text-align: center;
    color: #9aa0ad;
    font-size: 26rpx;
  }
</style>
