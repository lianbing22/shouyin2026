<template>
  <view class="channel-page">
    <view class="section">
      <view class="section-title">新增 / 编辑渠道</view>
      <view class="form-item">
        <text class="label">渠道名称</text>
        <input class="field" v-model="form.name" placeholder="如：门店海报、员工社群" />
      </view>
      <view class="form-item">
        <text class="label">渠道编码</text>
        <input class="field" v-model="form.code" placeholder="可选，便于统计归因" />
      </view>
      <view class="form-item">
        <text class="label">渠道状态</text>
        <radio-group class="field radios" @change="onStatusChange">
          <label><radio value="A" color="#ff5a66" :checked="form.status == 'A'" />启用</label>
          <label><radio value="N" color="#ff5a66" :checked="form.status == 'N'" />停用</label>
        </radio-group>
      </view>
      <button class="save-btn" type="warn" :loading="isSaving" @click="onSave">保存渠道</button>
    </view>

    <view class="list-title">渠道列表</view>
    <view class="channel-item" v-for="item in list" :key="item.id" @click="onEdit(item)">
      <view class="main">
        <text class="name">{{ item.name }}</text>
        <text class="code">{{ item.code || '未设置编码' }}</text>
      </view>
      <view class="stat">
        <text>{{ item.activityNum || 0 }} 个活动</text>
        <text :class="item.status == 'A' ? 'green' : 'gray'">{{ item.status == 'A' ? '启用' : '停用' }}</text>
      </view>
    </view>
    <view class="empty" v-if="!isLoading && list.length == 0">暂无渠道</view>
  </view>
</template>

<script>
  import * as GrowthApi from '@/api/merchant/growth'

  export default {
    data() {
      return {
        isLoading: false,
        isSaving: false,
        list: [],
        form: { id: '', name: '', code: '', status: 'A' }
      }
    },

    onShow() {
      this.loadList()
    },

    methods: {
      loadList() {
        this.isLoading = true
        GrowthApi.channelList({ page: 1 }, { load: false })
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

      onEdit(item) {
        this.form = { id: item.id, name: item.name || '', code: item.code || '', status: item.status || 'A' }
      },

      onStatusChange(e) {
        this.form.status = e.detail.value
      },

      onSave() {
        if (!this.form.name) {
          this.$toast('请输入渠道名称')
          return
        }
        this.isSaving = true
        const payload = {
          ...this.form,
          code: this.form.code || `CH${new Date().getTime()}`,
          type: this.form.type || 'DEFAULT'
        }
        GrowthApi.saveChannel(payload)
          .then(() => {
            this.isSaving = false
            this.form = { id: '', name: '', code: '', status: 'A' }
            this.$success('保存成功')
            this.loadList()
          })
          .catch(() => {
            this.isSaving = false
          })
      }
    }
  }
</script>

<style lang="scss" scoped>
  .channel-page {
    min-height: 100vh;
    padding: 20rpx;
    background: #f6f7fb;
  }
  .section,
  .channel-item {
    background: #fff;
    border-radius: 8rpx;
    box-shadow: 0 1rpx 6rpx rgba(0, 0, 0, 0.04);
  }
  .section {
    padding: 8rpx 24rpx 24rpx;
  }
  .section-title,
  .list-title {
    height: 72rpx;
    line-height: 72rpx;
    font-size: 28rpx;
    font-weight: bold;
    color: #20263a;
  }
  .form-item {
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
    text-align: right;
  }
  .radios {
    display: flex;
    justify-content: flex-end;
  }
  .radios label {
    margin-left: 26rpx;
    font-size: 26rpx;
  }
  .save-btn {
    margin-top: 24rpx;
    height: 76rpx;
    line-height: 76rpx;
    font-size: 28rpx;
  }
  .list-title {
    margin-top: 18rpx;
  }
  .channel-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16rpx;
    padding: 22rpx;
  }
  .name,
  .code,
  .stat text {
    display: block;
  }
  .name {
    font-size: 29rpx;
    font-weight: bold;
    color: #20263a;
  }
  .code {
    margin-top: 8rpx;
    font-size: 23rpx;
    color: #8a91a1;
  }
  .stat {
    text-align: right;
    font-size: 23rpx;
    color: #8a91a1;
  }
  .green {
    margin-top: 8rpx;
    color: #18b566;
  }
  .gray {
    margin-top: 8rpx;
    color: #909399;
  }
  .empty {
    padding: 80rpx 0;
    text-align: center;
    color: #9aa0ad;
    font-size: 26rpx;
  }
</style>
