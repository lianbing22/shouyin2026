<template>
  <view class="edit-page">
    <view class="section">
      <view class="section-title">基础信息</view>
      <view class="form-item">
        <text class="label">活动名称</text>
        <input class="field" v-model="form.name" placeholder="请输入活动名称" />
      </view>
      <view class="form-item">
        <text class="label">活动类型</text>
        <picker class="field picker" :range="activityTypes" range-key="name" @change="onActivityTypeChange">
          <text>{{ currentActivityTypeName }}</text>
        </picker>
      </view>
      <view class="form-item">
        <text class="label">活动渠道</text>
        <picker class="field picker" :range="channelList" range-key="name" @change="onChannelChange">
          <text>{{ currentChannelName || '请选择渠道' }}</text>
        </picker>
      </view>
      <view class="form-item">
        <text class="label">活动状态</text>
        <radio-group class="field radios" @change="onStatusChange">
          <label><radio value="A" color="#ff5a66" :checked="form.status == 'A'" />启用</label>
          <label><radio value="N" color="#ff5a66" :checked="form.status == 'N'" />停用</label>
        </radio-group>
      </view>
      <view class="form-item">
        <text class="label">开始时间</text>
        <picker class="field picker" mode="date" :value="form.beginTime" @change="onDateChange($event, 'beginTime')">
          <text>{{ form.beginTime || '请选择开始日期' }}</text>
        </picker>
      </view>
      <view class="form-item">
        <text class="label">结束时间</text>
        <picker class="field picker" mode="date" :value="form.endTime" @change="onDateChange($event, 'endTime')">
          <text>{{ form.endTime || '请选择结束日期' }}</text>
        </picker>
      </view>
    </view>

    <view class="section">
      <view class="section-title">裂变规则</view>
      <view class="form-item">
        <text class="label">奖励类型</text>
        <picker class="field picker" :range="rewardTypes" range-key="name" @change="onRewardTypeChange">
          <text>{{ currentRewardTypeName }}</text>
        </picker>
      </view>
      <view class="form-item" v-if="form.type == 'INVITE'">
        <text class="label">邀请奖励</text>
        <input class="field" type="digit" v-model="form.inviteReward" placeholder="邀请人奖励值" />
      </view>
      <view class="form-item">
        <text class="label">{{ form.type == 'STAMP' ? '兑换奖励' : '用户奖励' }}</text>
        <input class="field" type="digit" v-model="form.newUserReward" :placeholder="rewardValuePlaceholder" />
      </view>
      <view class="form-item" v-if="form.type == 'INVITE' || form.type == 'SHARE'">
        <text class="label">奖励上限</text>
        <input class="field" type="number" v-model="form.rewardLimit" placeholder="每人最高奖励次数" />
      </view>
      <view class="form-item">
        <text class="label">最低金额</text>
        <input class="field" type="digit" v-model="form.minOrderAmount" placeholder="0 表示不限" />
      </view>
      <view class="form-item" v-if="form.type == 'STAMP'">
        <text class="label">集满杯数</text>
        <input class="field" type="number" v-model="form.totalStampsRequired" placeholder="默认 8" />
      </view>
      <view class="form-item" v-if="form.type == 'MEMBER_DAY'">
        <text class="label">会员日</text>
        <picker class="field picker" :range="weekDays" range-key="name" @change="onWeekDayChange">
          <text>{{ currentWeekDayName }}</text>
        </picker>
      </view>
      <view class="textarea-item">
        <text class="label">活动说明</text>
        <textarea class="textarea" v-model="form.description" placeholder="面向员工运营的规则备注，便于门店统一口径" />
      </view>
    </view>

    <view class="footer-fixed">
      <button class="save-btn" type="warn" :loading="isSaving" @click="onSave">保存活动</button>
    </view>
  </view>
</template>

<script>
  import * as GrowthApi from '@/api/merchant/growth'

  export default {
    data() {
      return {
        activityId: '',
        isSaving: false,
        channelList: [],
        activityTypes: [
          { name: '邀请裂变', value: 'INVITE' },
          { name: '分享领券', value: 'SHARE' },
          { name: '集章卡', value: 'STAMP' },
          { name: '会员日', value: 'MEMBER_DAY' },
          { name: '生日券', value: 'BIRTHDAY' },
          { name: '新品券包', value: 'NEW_PRODUCT' }
        ],
        rewardTypes: [
          { name: '优惠券', value: 'COUPON' },
          { name: '积分', value: 'POINT' },
          { name: '余额', value: 'BALANCE' }
        ],
        weekDays: [
          { name: '周一', value: 1 },
          { name: '周二', value: 2 },
          { name: '周三', value: 3 },
          { name: '周四', value: 4 },
          { name: '周五', value: 5 },
          { name: '周六', value: 6 },
          { name: '周日', value: 7 }
        ],
        form: {
          id: '',
          name: '',
          type: 'INVITE',
          channelId: '',
          status: 'A',
          beginTime: '',
          endTime: '',
          rewardType: 'COUPON',
          inviteReward: '',
          newUserReward: '',
          rewardLimit: '',
          minOrderAmount: '',
          totalStampsRequired: 8,
          memberDayOfWeek: 1,
          description: ''
        }
      }
    },

    computed: {
      currentChannelName() {
        const item = this.channelList.find(channel => channel.id == this.form.channelId)
        return item ? item.name : ''
      },

      currentRewardTypeName() {
        const item = this.rewardTypes.find(type => type.value == this.form.rewardType)
        return item ? item.name : '请选择奖励类型'
      },

      currentActivityTypeName() {
        const item = this.activityTypes.find(type => type.value == this.form.type)
        return item ? item.name : '请选择活动类型'
      },

      currentWeekDayName() {
        const item = this.weekDays.find(day => day.value == this.form.memberDayOfWeek)
        return item ? item.name : '请选择会员日'
      },

      rewardValuePlaceholder() {
        return this.form.rewardType == 'COUPON' ? '填写优惠券ID' : '填写奖励数值'
      }
    },

    onLoad(options) {
      this.activityId = options.activityId || ''
      this.loadChannels()
      if (this.activityId) {
        this.loadInfo()
      }
    },

    methods: {
      loadInfo() {
        GrowthApi.activityInfo({ id: this.activityId, activityId: this.activityId })
          .then(result => {
            const data = result.data || {}
            this.form = {
              ...this.form,
              ...data,
              id: this.activityId,
              beginTime: this.formatDate(data.startTime || data.beginTime),
              endTime: this.formatDate(data.endTime)
            }
            this.parseGrowthJson(data)
          })
      },

      loadChannels() {
        GrowthApi.channelList({ page: 1, status: 'A' }, { load: false })
          .then(result => {
            const data = result.data || {}
            const rows = data.content || data.records || data.list || data
            this.channelList = Array.isArray(rows) ? rows : []
          })
      },

      onChannelChange(e) {
        const item = this.channelList[e.detail.value]
        this.form.channelId = item ? item.id : ''
      },

      onStatusChange(e) {
        this.form.status = e.detail.value
      },

      onActivityTypeChange(e) {
        const item = this.activityTypes[e.detail.value]
        this.form.type = item ? item.value : this.form.type
      },

      onDateChange(e, field) {
        this.form[field] = e.detail.value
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
          return ''
        }
        const pad = num => num < 10 ? `0${num}` : `${num}`
        return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
      },

      onRewardTypeChange(e) {
        const item = this.rewardTypes[e.detail.value]
        this.form.rewardType = item ? item.value : this.form.rewardType
      },

      onWeekDayChange(e) {
        const item = this.weekDays[e.detail.value]
        this.form.memberDayOfWeek = item ? item.value : this.form.memberDayOfWeek
      },

      parseGrowthJson(data = {}) {
        let rule = {}
        let reward = {}
        try {
          rule = data.ruleJson ? JSON.parse(data.ruleJson) : {}
          reward = data.rewardJson ? JSON.parse(data.rewardJson) : {}
        } catch (e) {
          rule = {}
          reward = {}
        }
        const inviteReward = reward.invitorReward || {}
        const userReward = reward.inviteeReward || reward.completionReward || reward.redeemReward || {}
        this.form.rewardType = userReward.type || inviteReward.type || this.form.rewardType
        this.form.inviteReward = this.getRewardValue(inviteReward)
        this.form.newUserReward = this.getRewardValue(userReward)
        this.form.rewardLimit = rule.maxRewardPerInvitor || rule.maxPerUser || ''
        this.form.minOrderAmount = rule.minOrderAmount || ''
        this.form.totalStampsRequired = rule.totalStampsRequired || 8
        this.form.memberDayOfWeek = rule.memberDayOfWeek || 1
      },

      getRewardValue(item = {}) {
        if (item.type == 'COUPON') return item.couponId || ''
        if (item.type == 'BALANCE') return item.amount || ''
        return item.point || ''
      },

      buildRewardItem(value, description) {
        const item = {
          type: this.form.rewardType,
          description
        }
        if (this.form.rewardType == 'COUPON') {
          item.couponId = Number(value || 0)
        } else if (this.form.rewardType == 'BALANCE') {
          item.amount = Number(value || 0)
        } else {
          item.point = Number(value || 0)
        }
        return item
      },

      buildRuleJson() {
        const rule = {
          trigger: this.form.type == 'INVITE' ? 'FIRST_PAY' : (this.form.type == 'STAMP' ? 'PAY' : this.form.type),
          minOrderAmount: Number(this.form.minOrderAmount || 0)
        }
        if (this.form.type == 'INVITE') {
          rule.maxRewardPerInvitor = Number(this.form.rewardLimit || 0)
        }
        if (this.form.type == 'SHARE') {
          rule.maxPerUser = Number(this.form.rewardLimit || 1)
        }
        if (this.form.type == 'STAMP') {
          rule.stampsPerOrder = 1
          rule.totalStampsRequired = Number(this.form.totalStampsRequired || 8)
        }
        if (this.form.type == 'MEMBER_DAY') {
          rule.memberDayOfWeek = Number(this.form.memberDayOfWeek || 1)
        }
        return JSON.stringify(rule)
      },

      buildRewardJson() {
        if (this.form.type == 'INVITE') {
          return JSON.stringify({
            invitorReward: this.buildRewardItem(this.form.inviteReward, '好友首单完成，邀请人获得奖励'),
            inviteeReward: this.buildRewardItem(this.form.newUserReward, '首单完成获得奖励')
          })
        }
        if (this.form.type == 'STAMP') {
          return JSON.stringify({
            completionReward: this.buildRewardItem(this.form.newUserReward, '集章兑换奖励'),
            redeemReward: this.buildRewardItem(this.form.newUserReward, '集章兑换奖励')
          })
        }
        return JSON.stringify({
          inviteeReward: this.buildRewardItem(this.form.newUserReward, '参与活动获得奖励')
        })
      },

      onSave() {
        if (!this.form.name) {
          this.$toast('请输入活动名称')
          return
        }
        this.isSaving = true
        const payload = {
          ...this.form,
          type: this.form.type || 'INVITE',
          startTime: this.form.beginTime,
          ruleJson: this.buildRuleJson(),
          rewardJson: this.buildRewardJson()
        }
        GrowthApi.saveActivity(payload)
          .then(() => {
            this.isSaving = false
            this.$success('保存成功')
            setTimeout(() => uni.navigateBack(), 800)
          })
          .catch(() => {
            this.isSaving = false
          })
      }
    }
  }
</script>

<style lang="scss" scoped>
  .edit-page {
    min-height: 100vh;
    padding: 20rpx 20rpx 130rpx;
    background: #f6f7fb;
  }
  .section {
    margin-bottom: 20rpx;
    padding: 8rpx 24rpx 10rpx;
    background: #fff;
    border-radius: 8rpx;
  }
  .section-title {
    height: 72rpx;
    line-height: 72rpx;
    font-size: 28rpx;
    font-weight: bold;
    color: #20263a;
    border-bottom: 1rpx solid #eef0f4;
  }
  .form-item,
  .textarea-item {
    display: flex;
    min-height: 88rpx;
    align-items: center;
    border-bottom: 1rpx solid #f0f2f6;
  }
  .label {
    width: 170rpx;
    font-size: 26rpx;
    color: #4a5160;
  }
  .field {
    flex: 1;
    min-height: 88rpx;
    line-height: 88rpx;
    font-size: 26rpx;
    color: #20263a;
    text-align: right;
  }
  .picker {
    color: #6b7280;
  }
  .radios {
    display: flex;
    justify-content: flex-end;
  }
  .radios label {
    margin-left: 26rpx;
    font-size: 26rpx;
  }
  .textarea-item {
    align-items: flex-start;
    padding: 24rpx 0;
  }
  .textarea {
    flex: 1;
    height: 180rpx;
    padding: 16rpx;
    box-sizing: border-box;
    font-size: 26rpx;
    background: #f8f9fc;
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
  .save-btn {
    height: 82rpx;
    line-height: 82rpx;
    font-size: 28rpx;
  }
</style>
