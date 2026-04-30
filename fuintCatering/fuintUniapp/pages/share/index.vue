<template>
  <mescroll-body ref="mescrollRef" :sticky="true" @init="mescrollInit" :down="{ use: false }" :up="upOption" @up="upCallback">
    <view class="share-page">
      <view class="poster">
        <view class="poster-copy">
          <view class="poster-kicker">邀请好友</view>
          <view class="poster-title">{{ shareInfo.title || '一起喝奶茶，奖励一起拿' }}</view>
          <view class="poster-desc">{{ shareInfo.description || '好友注册或下单后，你可以获得门店奖励。' }}</view>
        </view>
        <view class="poster-cup">
          <view class="straw"></view>
          <view class="cup">
            <view class="pearl pearl-a"></view>
            <view class="pearl pearl-b"></view>
            <view class="pearl pearl-c"></view>
          </view>
        </view>
      </view>

      <view class="progress-panel">
        <view class="progress-head">
          <view>
            <view class="panel-title">奖励进度</view>
            <view class="panel-subtitle">已邀请 {{ progress.inviteCount }} 人，已获得 {{ progress.rewardCount }} 份奖励</view>
          </view>
          <view class="progress-badge">{{ progress.rate }}%</view>
        </view>
        <view class="progress-track">
          <view class="progress-fill" :style="{ width: progress.rate + '%' }"></view>
        </view>
        <view class="progress-tips">{{ progress.nextText }}</view>
      </view>

      <view class="share-actions">
        <button class="share-action primary" open-type="share" @click="doShare('share')">微信邀请</button>
        <view class="share-action secondary" @click="receiveShareReward">领取福利</view>
        <view class="share-action secondary" @click="doShare('copy')">复制链接</view>
      </view>

      <view class="section">
        <view class="section-head">
          <view>
            <view class="section-title">奖励列表</view>
            <view class="section-desc">完成任务后奖励会展示在这里</view>
          </view>
          <view class="section-link" @click="goGrowth">更多活动</view>
        </view>
        <view class="reward-list" v-if="rewardList.length">
          <view class="reward-item" v-for="(item, index) in rewardList" :key="item.id || index">
            <view class="reward-icon">奖</view>
            <view class="reward-content">
              <view class="reward-name">{{ item.name || item.title || '邀请奖励' }}</view>
              <view class="reward-desc">{{ item.description || item.remark || formatDateTime(item.createTime) || '奖励待发放' }}</view>
            </view>
            <view class="reward-status">{{ item.statusName || item.status || '待领取' }}</view>
          </view>
        </view>
        <view class="empty-line" v-else>暂无奖励，先邀请好友试试。</view>
      </view>

      <view class="section invite-section">
        <view class="section-head">
          <view>
            <view class="section-title">邀请记录</view>
            <view class="section-desc">保持原邀请接口兼容展示</view>
          </view>
        </view>

        <view class="share-list" v-if="list.content.length">
          <view class="share-item" v-for="(item, index) in list.content" :key="item.id || index">
            <view class="avatar-wrap">
              <image class="avatar" :src="getInviteAvatar(item)"></image>
            </view>
            <view class="invite-info">
              <view class="invite-name">{{ getInviteName(item) }}</view>
              <view class="invite-no">会员号：{{ getInviteNo(item) }}</view>
              <view class="invite-time">邀请时间：{{ item.createTime | timeFormat('yyyy-mm-dd hh:MM') }}</view>
            </view>
          </view>
        </view>
        <view class="empty-line" v-else>暂无邀请记录。</view>
      </view>
    </view>
  </mescroll-body>
</template>

<script>
  import MescrollBody from '@/components/mescroll-uni/mescroll-body.vue'
  import MescrollMixin from '@/components/mescroll-uni/mescroll-mixins'
  import * as ShareApi from '@/api/share'
  import * as GrowthApi from '@/api/growth'
  import { getEmptyPaginateObj, getMoreListData } from '@/utils/app'
  import config from '@/config'

  const pageSize = 15

  export default {
    components: {
      MescrollBody
    },
    mixins: [MescrollMixin],
    data() {
      return {
        url: '',
        activityId: '',
        shareInfo: {},
        rewardList: [],
        progress: {
          inviteCount: 0,
          rewardCount: 0,
          rate: 0,
          nextText: '邀请好友后可点亮奖励进度'
        },
        list: getEmptyPaginateObj(),
        upOption: {
          auto: true,
          page: { size: pageSize },
          noMoreSize: 3,
          empty: {
            use: false
          }
        }
      }
    },
    onLoad(options) {
      this.activityId = options.activityId || uni.getStorageSync('activityId') || ''
      this.getShareInfo()
      this.getRewardList()
      this.track('share_page_view')
    },
    methods: {
      upCallback(page) {
        this.getShareList(page.num)
          .then(list => {
            const curPageLen = list.content ? list.content.length : 0
            const totalSize = list.totalElements || this.list.content.length
            this.mescroll.endBySize(curPageLen, totalSize)
          })
          .catch(() => this.mescroll.endErr())
      },
      getShareList(pageNo = 1) {
        return new Promise((resolve, reject) => {
          ShareApi.list({ page: pageNo }, { load: false })
            .then(result => {
              const data = result.data || {}
              const newList = data.paginationResponse || data.page || data
              this.url = data.url || this.url
              this.list.content = getMoreListData(newList, this.list, pageNo)
              this.updateProgress(data)
              resolve(newList)
            })
            .catch(() => reject())
        })
      },
      getShareInfo() {
        GrowthApi.shareInfo({
          activityId: this.activityId
        }, { load: false }).then(res => {
          this.shareInfo = res.data || {}
          this.url = this.shareInfo.url || this.shareInfo.link || this.url
          this.updateProgress(this.shareInfo)
        }).catch(() => {})
      },
      getRewardList() {
        GrowthApi.rewardList({
          activityId: this.activityId,
          page: 1,
          pageSize: 20
        }, { load: false }).then(res => {
          const data = res.data || {}
          const page = data.paginationResponse || data.page || data
          this.rewardList = Array.isArray(data) ? data : (page.content || page.records || data.list || [])
          this.updateProgress(data)
        }).catch(() => {
          this.rewardList = []
        })
      },
      updateProgress(data = {}) {
        const inviteCount = Number(data.inviteCount || data.invitedCount || this.list.content.length || 0)
        const rewardCount = Number(data.rewardCount || data.receivedCount || this.rewardList.length || 0)
        const targetCount = Number(data.targetCount || data.nextTarget || 5) || 5
        const rate = Math.min(100, Math.floor((inviteCount / targetCount) * 100))
        this.progress = {
          inviteCount,
          rewardCount,
          rate,
          nextText: data.nextText || (inviteCount >= targetCount ? '本阶段奖励已达成，继续邀请可获得更多惊喜' : `再邀请 ${targetCount - inviteCount} 人可解锁下一份奖励`)
        }
      },
      doShare(action) {
        this.track(action === 'copy' ? 'share_copy_click' : 'share_wechat_click')
        if (action !== 'copy') {
          return false
        }
        this.copyShareLink()
      },
      receiveShareReward() {
        this.track('share_reward_receive_click')
        const attribution = uni.getStorageSync('growthAttribution') || {}
        GrowthApi.shareReward({
          activityId: this.activityId,
          channelCode: attribution.channelCode || uni.getStorageSync('channelCode') || '',
          spm: attribution.spm || uni.getStorageSync('spm') || '',
          shareId: attribution.shareId || uni.getStorageSync('shareId') || ''
        }, { load: true }).then(() => {
          uni.showToast({
            title: '福利已领取',
            icon: 'none'
          })
          this.getRewardList()
        }).catch(() => {})
      },
      copyShareLink() {
        let copyContent = this.getShareLink()
        // #ifdef MP-WEIXIN
        ShareApi.getMiniAppLink({
          path: 'pages/index/index',
          query: this.getShareParams()
        }).then(res => {
          const link = (res && res.link) || (res && res.data && res.data.link)
          if (link) {
            copyContent = link
          }
          this.setClipboard(copyContent)
        }).catch(() => this.setClipboard(copyContent))
        return
        // #endif
        this.setClipboard(copyContent)
      },
      setClipboard(copyContent) {
        uni.setClipboardData({
          data: copyContent,
          success: () => {
            uni.showToast({
              title: '复制成功',
              icon: 'none'
            })
          },
          fail: () => {
            uni.showToast({
              title: '复制失败',
              icon: 'none'
            })
          }
        })
      },
      getShareParams() {
        return this.$getShareUrlParams({
          activityId: this.activityId,
          channelCode: uni.getStorageSync('channelCode') || ''
        })
      },
      getShareLink() {
        const baseUrl = this.shareInfo.url || this.shareInfo.link || this.url || ''
        return `${baseUrl}#?${this.getShareParams()}`
      },
      getInviteAvatar(item) {
        return (item.subUserInfo && item.subUserInfo.avatar) || item.avatar || '/static/empty.png'
      },
      getInviteName(item) {
        return (item.subUserInfo && item.subUserInfo.name) || item.name || '好友'
      },
      getInviteNo(item) {
        return (item.subUserInfo && item.subUserInfo.userNo) || item.userNo || '--'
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
          return ''
        }
        const pad = num => num < 10 ? `0${num}` : `${num}`
        return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
      },
      goGrowth() {
        this.track('growth_entry_click')
        uni.navigateTo({
          url: '/pages/growth/index'
        })
      },
      track(eventCode) {
        GrowthApi.track({
          eventCode,
          page: 'pages/share/index',
          activityId: this.activityId,
          ...(uni.getStorageSync('growthAttribution') || {})
        }).catch(() => {})
      }
    },
    onShareAppMessage() {
      this.track('share_wechat')
      return {
        title: this.shareInfo.shareTitle || this.shareInfo.title || config.name,
        path: `/pages/index/index?${this.getShareParams()}`
      }
    },
    onShareTimeline() {
      return {
        title: this.shareInfo.shareTitle || this.shareInfo.title || config.name,
        path: `/pages/index/index?${this.getShareParams()}`
      }
    }
  }
</script>

<style lang="scss" scoped>
  .share-page {
    min-height: 100vh;
    padding: 24rpx;
    background: #fff7f0;
  }

  .poster {
    display: flex;
    justify-content: space-between;
    min-height: 300rpx;
    padding: 36rpx 32rpx;
    border-radius: 8rpx;
    background: linear-gradient(135deg, #ff6b9d 0%, #ff9a62 58%, #ffd166 100%);
    color: #fff;
    overflow: hidden;
  }

  .poster-copy {
    width: 64%;
  }

  .poster-kicker {
    display: inline-flex;
    padding: 8rpx 18rpx;
    border-radius: 999rpx;
    background: rgba(255, 255, 255, .24);
    font-size: 22rpx;
  }

  .poster-title {
    margin-top: 26rpx;
    font-size: 42rpx;
    font-weight: 700;
    line-height: 1.25;
  }

  .poster-desc {
    margin-top: 18rpx;
    font-size: 25rpx;
    line-height: 1.6;
  }

  .poster-cup {
    position: relative;
    width: 170rpx;
    height: 230rpx;
    margin-top: 26rpx;
  }

  .straw {
    position: absolute;
    top: -12rpx;
    right: 54rpx;
    width: 18rpx;
    height: 108rpx;
    border-radius: 20rpx;
    background: #2a9d8f;
    transform: rotate(14deg);
  }

  .cup {
    position: absolute;
    right: 8rpx;
    bottom: 0;
    width: 132rpx;
    height: 178rpx;
    border-radius: 18rpx 18rpx 34rpx 34rpx;
    background: #fff;
  }

  .pearl {
    position: absolute;
    width: 22rpx;
    height: 22rpx;
    border-radius: 50%;
    background: #5b3727;
  }

  .pearl-a { left: 28rpx; bottom: 28rpx; }
  .pearl-b { left: 60rpx; bottom: 54rpx; }
  .pearl-c { right: 26rpx; bottom: 30rpx; }

  .progress-panel,
  .section {
    margin-top: 20rpx;
    padding: 28rpx;
    border-radius: 8rpx;
    background: #fff;
  }

  .progress-head,
  .section-head,
  .reward-item,
  .share-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .panel-title,
  .section-title {
    color: #2f2a28;
    font-size: 31rpx;
    font-weight: 700;
  }

  .panel-subtitle,
  .section-desc {
    margin-top: 8rpx;
    color: #9b8275;
    font-size: 23rpx;
  }

  .progress-badge {
    flex: none;
    color: #e76f51;
    font-size: 34rpx;
    font-weight: 700;
  }

  .progress-track {
    height: 18rpx;
    margin-top: 24rpx;
    border-radius: 999rpx;
    background: #fff0e5;
    overflow: hidden;
  }

  .progress-fill {
    height: 100%;
    border-radius: 999rpx;
    background: linear-gradient(90deg, #ff6b9d, #f4a261);
  }

  .progress-tips {
    margin-top: 18rpx;
    color: #7d6a62;
    font-size: 24rpx;
  }

  .share-actions {
    display: flex;
    gap: 18rpx;
    margin-top: 20rpx;
  }

  .share-action {
    flex: 1;
    height: 84rpx;
    border-radius: 999rpx;
    font-size: 28rpx;
    line-height: 84rpx;
    text-align: center;
  }

  .primary {
    background: #ff6b9d;
    color: #fff;
    font-weight: 700;
  }

  .secondary {
    border: 1rpx solid #ffd0aa;
    background: #fff;
    color: #e76f51;
  }

  .section-link {
    flex: none;
    padding: 10rpx 18rpx;
    border-radius: 999rpx;
    background: #fff0e5;
    color: #e76f51;
    font-size: 23rpx;
  }

  .reward-list {
    margin-top: 18rpx;
  }

  .reward-item {
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f3e3da;
  }

  .reward-icon {
    flex: none;
    width: 58rpx;
    height: 58rpx;
    margin-right: 18rpx;
    border-radius: 50%;
    background: #ffd166;
    color: #704214;
    font-size: 24rpx;
    font-weight: 700;
    line-height: 58rpx;
    text-align: center;
  }

  .reward-content,
  .invite-info {
    flex: 1;
    min-width: 0;
  }

  .reward-name,
  .invite-name {
    color: #2f2a28;
    font-size: 27rpx;
    font-weight: 700;
  }

  .reward-desc,
  .invite-no,
  .invite-time {
    margin-top: 8rpx;
    color: #9b8275;
    font-size: 23rpx;
  }

  .reward-status {
    flex: none;
    margin-left: 16rpx;
    color: #e76f51;
    font-size: 24rpx;
  }

  .invite-section {
    margin-bottom: 24rpx;
  }

  .share-list {
    margin-top: 12rpx;
  }

  .share-item {
    justify-content: flex-start;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f3e3da;
  }

  .avatar-wrap {
    flex: none;
    width: 88rpx;
    height: 88rpx;
    margin-right: 18rpx;
  }

  .avatar {
    width: 88rpx;
    height: 88rpx;
    border-radius: 50%;
    background: #f5ded1;
  }

  .empty-line {
    padding: 28rpx 0 6rpx;
    color: #9b8275;
    font-size: 24rpx;
  }
</style>
