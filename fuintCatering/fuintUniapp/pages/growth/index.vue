<template>
  <view class="growth-page">
    <view class="hero">
      <view class="hero-copy">
        <view class="eyebrow">奶茶福利站</view>
        <view class="hero-title">今天也有甜甜的活动</view>
        <view class="hero-subtitle">领券、集章、邀请奖励和会员日优惠都在这里。</view>
      </view>
      <view class="hero-cup">
        <view class="cup-lid"></view>
        <view class="cup-body">
          <view class="cup-bubble bubble-a"></view>
          <view class="cup-bubble bubble-b"></view>
          <view class="cup-bubble bubble-c"></view>
        </view>
      </view>
    </view>

    <view class="quick-grid">
      <view class="quick-item" @click="goShare">
        <view class="quick-icon invite">邀</view>
        <view class="quick-title">邀请有礼</view>
        <view class="quick-desc">好友下单拿奖励</view>
      </view>
      <view class="quick-item" @click="goCoupon">
        <view class="quick-icon coupon">券</view>
        <view class="quick-title">新人领券</view>
        <view class="quick-desc">下单前先领一张</view>
      </view>
      <view class="quick-item" @click="goStampCard">
        <view class="quick-icon stamp">章</view>
        <view class="quick-title">集章换饮</view>
        <view class="quick-desc">每杯都算数</view>
      </view>
      <view class="quick-item" @click="goMemberDay">
        <view class="quick-icon day">日</view>
        <view class="quick-title">会员日</view>
        <view class="quick-desc">固定日享特价</view>
      </view>
    </view>

    <view class="section-head">
      <view>
        <view class="section-title">进行中的活动</view>
        <view class="section-subtitle">挑一个喜欢的，马上参加</view>
      </view>
      <view class="refresh" @click="getActivityList">刷新</view>
    </view>

    <view class="activity-list" v-if="activityList.length">
      <view class="activity-card" v-for="item in activityList" :key="item.id || item.activityId" @click="goDetail(item)">
        <view class="activity-main">
          <view class="activity-tag">{{ getActivityTypeText(item) }}</view>
          <view class="activity-title">{{ item.title || item.name || '门店福利活动' }}</view>
          <view class="activity-desc">{{ item.description || item.subTitle || item.remark || '到店下单、邀请好友都能获得更多奖励。' }}</view>
          <view class="activity-meta">
            <text>{{ activityTimeText(item) }}</text>
          </view>
        </view>
        <view class="activity-action">去看看</view>
      </view>
    </view>

    <empty v-else :isLoading="isLoading" tips="暂无活动，先喝杯喜欢的吧~"></empty>
  </view>
</template>

<script>
  import Empty from '@/components/empty'
  import * as GrowthApi from '@/api/growth'

  export default {
    components: {
      Empty
    },
    data() {
      return {
        isLoading: true,
        activityList: [],
        attribution: {}
      }
    },
    onLoad(options) {
      this.attribution = this.getAttribution(options)
      this.reportAttribution()
      this.track('growth_index_view')
      this.getActivityList()
    },
    onPullDownRefresh() {
      this.getActivityList().finally(() => uni.stopPullDownRefresh())
    },
    methods: {
      getAttribution(options = {}) {
        return {
          ...(uni.getStorageSync('growthAttribution') || {}),
          ...options
        }
      },
      reportAttribution() {
        if (!Object.keys(this.attribution).length) {
          return
        }
        GrowthApi.attribution(this.attribution).catch(() => {})
      },
      track(eventCode, extra = {}) {
        GrowthApi.track({
          eventCode,
          page: 'pages/growth/index',
          ...this.attribution,
          ...extra
        }).catch(() => {})
      },
      getActivityList() {
        this.isLoading = true
        return GrowthApi.activityList({
          page: 1,
          pageSize: 20,
          ...this.attribution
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
      getActivityTypeText(item) {
        const type = item.type || item.activityType || ''
        const map = {
          coupon: '领券',
          invite: '邀请',
          stamp: '集章',
          member_day: '会员日',
          SHARE: '领券',
          INVITE: '邀请',
          STAMP: '集章',
          MEMBER_DAY: '会员日'
        }
        return map[type] || item.typeName || '福利'
      },
      activityTimeText(item = {}) {
        const start = this.formatDate(item.startTime || item.beginTime)
        const end = this.formatDate(item.endTime)
        if (start && end) {
          return `${start} 至 ${end}`
        }
        return start || end || '长期有效'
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
      goDetail(item) {
        const activityId = item.activityId || item.id
        this.track('activity_click', { activityId })
        uni.navigateTo({
          url: `/pages/growth/detail?activityId=${activityId || ''}`
        })
      },
      goShare() {
        this.track('share_entry_click')
        uni.navigateTo({
          url: '/pages/share/index'
        })
      },
      trackOnly(eventCode) {
        this.track(eventCode)
        uni.showToast({
          title: '活动即将开放',
          icon: 'none'
        })
      },
      goCoupon() {
        this.track('coupon_click')
        const stampActivity = this.activityList.find(a => a.type === 'SHARE')
        if (stampActivity) {
          uni.navigateTo({ url: `/pages/growth/detail?activityId=${stampActivity.id || stampActivity.activityId}` })
        } else {
          uni.showToast({ title: '暂无可领优惠券', icon: 'none' })
        }
      },
      goStampCard() {
        this.track('stamp_click')
        const stampActivity = this.activityList.find(a => a.type === 'STAMP')
        if (stampActivity) {
          uni.navigateTo({ url: `/pages/growth/stamp?activityId=${stampActivity.id || stampActivity.activityId}` })
        } else {
          uni.navigateTo({ url: '/pages/growth/stamp' })
        }
      },
      goMemberDay() {
        this.track('member_day_click')
        const memberActivity = this.activityList.find(a => a.type === 'MEMBER_DAY')
        if (memberActivity) {
          uni.navigateTo({ url: `/pages/growth/detail?activityId=${memberActivity.id || memberActivity.activityId}` })
        } else {
          uni.showToast({ title: '暂无会员日活动', icon: 'none' })
        }
      }
    }
  }
</script>

<style lang="scss" scoped>
  .growth-page {
    min-height: 100vh;
    padding: 24rpx;
    background: #fff7f0;
  }

  .hero {
    display: flex;
    justify-content: space-between;
    min-height: 300rpx;
    padding: 36rpx 32rpx;
    overflow: hidden;
    border-radius: 8rpx;
    background: linear-gradient(135deg, #ff6b9d 0%, #ff9a62 52%, #ffd166 100%);
    color: #fff;
  }

  .hero-copy {
    width: 62%;
  }

  .eyebrow {
    display: inline-flex;
    padding: 8rpx 18rpx;
    border-radius: 999rpx;
    background: rgba(255, 255, 255, .24);
    font-size: 22rpx;
  }

  .hero-title {
    margin-top: 28rpx;
    font-size: 44rpx;
    font-weight: 700;
    line-height: 1.25;
  }

  .hero-subtitle {
    margin-top: 18rpx;
    font-size: 25rpx;
    line-height: 1.6;
  }

  .hero-cup {
    position: relative;
    width: 180rpx;
    height: 220rpx;
    margin-top: 34rpx;
  }

  .cup-lid {
    width: 160rpx;
    height: 28rpx;
    margin-left: 10rpx;
    border-radius: 28rpx;
    background: #fff5da;
  }

  .cup-body {
    position: relative;
    width: 138rpx;
    height: 176rpx;
    margin: 8rpx auto 0;
    border-radius: 16rpx 16rpx 34rpx 34rpx;
    background: #fff;
    opacity: .95;
  }

  .cup-bubble {
    position: absolute;
    width: 20rpx;
    height: 20rpx;
    border-radius: 50%;
    background: #5b3727;
  }

  .bubble-a { left: 28rpx; bottom: 26rpx; }
  .bubble-b { left: 64rpx; bottom: 48rpx; }
  .bubble-c { right: 28rpx; bottom: 24rpx; }

  .quick-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 14rpx;
    margin-top: 20rpx;
  }

  .quick-item {
    padding: 20rpx 10rpx;
    border-radius: 8rpx;
    background: #fff;
    text-align: center;
  }

  .quick-icon {
    width: 56rpx;
    height: 56rpx;
    margin: 0 auto 12rpx;
    border-radius: 50%;
    color: #fff;
    font-size: 26rpx;
    font-weight: 700;
    line-height: 56rpx;
  }

  .invite { background: #ff6b9d; }
  .coupon { background: #f4a261; }
  .stamp { background: #2a9d8f; }
  .day { background: #e76f51; }

  .quick-title {
    color: #2f2a28;
    font-size: 24rpx;
    font-weight: 600;
  }

  .quick-desc {
    margin-top: 8rpx;
    color: #9b8275;
    font-size: 20rpx;
  }

  .section-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin: 34rpx 2rpx 18rpx;
  }

  .section-title {
    color: #2f2a28;
    font-size: 34rpx;
    font-weight: 700;
  }

  .section-subtitle {
    margin-top: 8rpx;
    color: #9b8275;
    font-size: 24rpx;
  }

  .refresh {
    padding: 12rpx 22rpx;
    border: 1rpx solid #ffd0aa;
    border-radius: 999rpx;
    color: #e76f51;
    font-size: 24rpx;
  }

  .activity-card {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 18rpx;
    padding: 26rpx;
    border-radius: 8rpx;
    background: #fff;
  }

  .activity-main {
    flex: 1;
    min-width: 0;
  }

  .activity-tag {
    display: inline-flex;
    padding: 6rpx 14rpx;
    border-radius: 999rpx;
    background: #fff0e5;
    color: #e76f51;
    font-size: 22rpx;
  }

  .activity-title {
    margin-top: 16rpx;
    color: #2f2a28;
    font-size: 31rpx;
    font-weight: 700;
  }

  .activity-desc {
    margin-top: 12rpx;
    color: #7d6a62;
    font-size: 24rpx;
    line-height: 1.5;
  }

  .activity-meta {
    display: flex;
    gap: 12rpx;
    margin-top: 16rpx;
    color: #b19a8f;
    font-size: 22rpx;
  }

  .activity-action {
    flex: none;
    margin-left: 20rpx;
    padding: 14rpx 22rpx;
    border-radius: 999rpx;
    background: #ff6b9d;
    color: #fff;
    font-size: 24rpx;
  }
</style>
