<template>
  <view class="detail-page">
    <view class="top-panel">
      <view class="type-pill">{{ activity.typeName || getTypeName(activity) }}</view>
      <view class="title">{{ activity.title || activity.name || '门店福利活动' }}</view>
      <view class="desc">{{ activity.description || activity.subTitle || '参与活动，领取属于你的奶茶小确幸。' }}</view>
      <view class="time">{{ activityTimeText(activity) }}</view>
    </view>

    <view class="action-band">
      <view class="action-item" @click="handleAction('coupon_receive')">
        <view class="action-icon coupon">券</view>
        <view class="action-title">领券</view>
        <view class="action-desc">到店点单前可用</view>
      </view>
      <view class="action-item" @click="goShare">
        <view class="action-icon invite">邀</view>
        <view class="action-title">邀请</view>
        <view class="action-desc">好友注册下单</view>
      </view>
      <view class="action-item" @click="handleAction('stamp_collect')">
        <view class="action-icon stamp">章</view>
        <view class="action-title">集章</view>
        <view class="action-desc">累计兑换饮品</view>
      </view>
      <view class="action-item" @click="handleAction('member_day_join')">
        <view class="action-icon day">日</view>
        <view class="action-title">会员日</view>
        <view class="action-desc">专属折扣提醒</view>
      </view>
    </view>

    <view class="section">
      <view class="section-title">活动说明</view>
      <view class="rule-list">
        <view class="rule-item" v-for="(rule, index) in rules" :key="index">
          <view class="rule-dot">{{ index + 1 }}</view>
          <view class="rule-text">{{ rule }}</view>
        </view>
      </view>
    </view>

    <view class="section">
      <view class="section-title">奖励预览</view>
      <view class="reward-row" v-for="(reward, index) in rewards" :key="index">
        <view>
          <view class="reward-title">{{ reward.name || reward.title || '奶茶奖励' }}</view>
          <view class="reward-desc">{{ reward.description || reward.remark || '完成活动任务后发放' }}</view>
        </view>
        <view class="reward-status">{{ reward.statusName || reward.status || '待领取' }}</view>
      </view>
      <view class="empty-reward" v-if="!rewards.length">奖励配置中，请稍后再来看看。</view>
    </view>

    <view class="bottom-bar">
      <button class="share-btn" open-type="share" @click="track('activity_share_click')">分享给好友</button>
      <view class="primary-btn" @click="handleAction('activity_join')">立即参与</view>
    </view>
  </view>
</template>

<script>
  import config from '@/config'
  import * as GrowthApi from '@/api/growth'

  export default {
    data() {
      return {
        activityId: '',
        activity: {},
        rewards: [],
        attribution: {}
      }
    },
    computed: {
      rules() {
        const rules = this.activity.rules || this.activity.ruleList
        if (Array.isArray(rules) && rules.length) {
          return rules
        }
        if (this.activity.rule) {
          return String(this.activity.rule).split('\n').filter(item => item)
        }
        return ['活动奖励以实际到账为准。', '同一用户参与次数以门店活动规则为准。', '如有疑问，可联系门店工作人员。']
      }
    },
    onLoad(options) {
      this.activityId = options.activityId || options.id || ''
      this.attribution = {
        ...(uni.getStorageSync('growthAttribution') || {}),
        ...options
      }
      this.track('growth_detail_view')
      this.getDetail()
      this.getRewards()
    },
    methods: {
      getDetail() {
        GrowthApi.activityDetail({
          activityId: this.activityId
        }, { load: true }).then(res => {
          this.activity = res.data || {}
          uni.setNavigationBarTitle({
            title: this.activity.title || this.activity.name || '活动详情'
          })
        }).catch(() => {})
      },
      getRewards() {
        GrowthApi.rewardList({
          activityId: this.activityId,
          page: 1,
          pageSize: 10
        }, { load: false }).then(res => {
          const data = res.data || {}
          const page = data.paginationResponse || data.page || data
          this.rewards = Array.isArray(data) ? data : (page.content || page.records || data.list || [])
        }).catch(() => {
          this.rewards = []
        })
      },
      getTypeName(item) {
        const type = item.type || item.activityType
        const map = {
          coupon: '领券活动',
          invite: '邀请活动',
          stamp: '集章活动',
          member_day: '会员日',
          SHARE: '领券活动',
          INVITE: '邀请活动',
          STAMP: '集章活动',
          MEMBER_DAY: '会员日'
        }
        return map[type] || '福利活动'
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
      track(eventCode, extra = {}) {
        GrowthApi.track({
          eventCode,
          page: 'pages/growth/detail',
          activityId: this.activityId,
          ...this.attribution,
          ...extra
        }).catch(() => {})
      },
      handleAction(eventCode) {
        this.track(eventCode)
        const type = this.activity.type || this.activity.activityType || ''
        if (eventCode === 'activity_join') {
          if (type === 'INVITE') {
            this.goShare()
            return
          }
          if (type === 'STAMP') {
            uni.navigateTo({ url: `/pages/growth/stamp?activityId=${this.activityId}` })
            return
          }
          if (type === 'MEMBER_DAY') {
            this.receiveCurrentReward('MEMBER_DAY')
            return
          }
          this.receiveCurrentReward(type || 'SHARE')
          return
        }
        if (eventCode === 'stamp_collect') {
          uni.navigateTo({ url: `/pages/growth/stamp?activityId=${this.activityId}` })
          return
        }
        if (eventCode === 'member_day_join') {
          this.receiveCurrentReward('MEMBER_DAY')
          return
        }
        this.receiveCurrentReward(type || 'SHARE')
      },
      receiveCurrentReward(eventType) {
        const attribution = uni.getStorageSync('growthAttribution') || {}
        GrowthApi.receiveReward({
          activityId: this.activityId,
          eventType,
          channelCode: attribution.channelCode || uni.getStorageSync('channelCode') || '',
          spm: attribution.spm || uni.getStorageSync('spm') || '',
          shareId: attribution.shareId || uni.getStorageSync('shareId') || ''
        }, { load: true }).then(() => {
          uni.showToast({
            title: '福利已领取',
            icon: 'none'
          })
          this.getRewards()
        }).catch(() => {})
      },
      goShare() {
        this.track('activity_invite_click')
        uni.navigateTo({
          url: `/pages/share/index?activityId=${this.activityId}`
        })
      }
    },
    onShareAppMessage() {
      this.track('activity_share')
      return {
        title: this.activity.shareTitle || this.activity.title || config.name,
        path: `/pages/growth/detail?activityId=${this.activityId}&${this.$getShareUrlParams({ activityId: this.activityId })}`
      }
    },
    onShareTimeline() {
      return {
        title: this.activity.shareTitle || this.activity.title || config.name,
        path: `/pages/growth/detail?activityId=${this.activityId}&${this.$getShareUrlParams({ activityId: this.activityId })}`
      }
    }
  }
</script>

<style lang="scss" scoped>
  .detail-page {
    min-height: 100vh;
    padding: 24rpx 24rpx 150rpx;
    background: #fff7f0;
  }

  .top-panel {
    padding: 36rpx 32rpx;
    border-radius: 8rpx;
    background: linear-gradient(135deg, #ff6b9d, #ff9a62);
    color: #fff;
  }

  .type-pill {
    display: inline-flex;
    padding: 8rpx 18rpx;
    border-radius: 999rpx;
    background: rgba(255, 255, 255, .24);
    font-size: 22rpx;
  }

  .title {
    margin-top: 24rpx;
    font-size: 42rpx;
    font-weight: 700;
    line-height: 1.3;
  }

  .desc {
    margin-top: 18rpx;
    font-size: 26rpx;
    line-height: 1.6;
  }

  .time {
    margin-top: 22rpx;
    font-size: 23rpx;
  }

  .action-band {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 14rpx;
    margin-top: 20rpx;
  }

  .action-item {
    padding: 22rpx 10rpx;
    border-radius: 8rpx;
    background: #fff;
    text-align: center;
  }

  .action-icon {
    width: 58rpx;
    height: 58rpx;
    margin: 0 auto 12rpx;
    border-radius: 50%;
    color: #fff;
    font-size: 26rpx;
    font-weight: 700;
    line-height: 58rpx;
  }

  .coupon { background: #f4a261; }
  .invite { background: #ff6b9d; }
  .stamp { background: #2a9d8f; }
  .day { background: #e76f51; }

  .action-title {
    color: #2f2a28;
    font-size: 24rpx;
    font-weight: 700;
  }

  .action-desc {
    margin-top: 8rpx;
    color: #9b8275;
    font-size: 20rpx;
  }

  .section {
    margin-top: 20rpx;
    padding: 28rpx;
    border-radius: 8rpx;
    background: #fff;
  }

  .section-title {
    color: #2f2a28;
    font-size: 31rpx;
    font-weight: 700;
  }

  .rule-list {
    margin-top: 20rpx;
  }

  .rule-item {
    display: flex;
    margin-bottom: 18rpx;
  }

  .rule-dot {
    flex: none;
    width: 36rpx;
    height: 36rpx;
    margin-right: 14rpx;
    border-radius: 50%;
    background: #fff0e5;
    color: #e76f51;
    font-size: 22rpx;
    line-height: 36rpx;
    text-align: center;
  }

  .rule-text {
    flex: 1;
    color: #6f5c54;
    font-size: 25rpx;
    line-height: 1.5;
  }

  .reward-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 22rpx 0;
    border-bottom: 1rpx solid #f3e3da;
  }

  .reward-title {
    color: #2f2a28;
    font-size: 27rpx;
    font-weight: 700;
  }

  .reward-desc {
    margin-top: 8rpx;
    color: #9b8275;
    font-size: 23rpx;
  }

  .reward-status {
    flex: none;
    margin-left: 20rpx;
    color: #e76f51;
    font-size: 24rpx;
  }

  .empty-reward {
    padding: 30rpx 0 8rpx;
    color: #9b8275;
    font-size: 24rpx;
  }

  .bottom-bar {
    position: fixed;
    right: 0;
    bottom: 0;
    left: 0;
    display: flex;
    gap: 18rpx;
    padding: 18rpx 24rpx 30rpx;
    background: #fff;
    box-shadow: 0 -8rpx 30rpx rgba(80, 42, 25, .08);
  }

  .share-btn,
  .primary-btn {
    flex: 1;
    height: 82rpx;
    border-radius: 999rpx;
    font-size: 28rpx;
    line-height: 82rpx;
    text-align: center;
  }

  .share-btn {
    border: 1rpx solid #ffd0aa;
    background: #fff;
    color: #e76f51;
  }

  .primary-btn {
    background: #ff6b9d;
    color: #fff;
    font-weight: 700;
  }
</style>
