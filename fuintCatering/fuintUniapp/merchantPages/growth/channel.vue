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
    <view class="channel-item" v-for="item in list" :key="item.id">
      <view class="main" @click="onEdit(item)">
        <text class="name">{{ item.name }}</text>
        <text class="code">{{ item.code || '未设置编码' }}</text>
      </view>
      <view class="right-col">
        <view class="stat">
          <text>{{ item.activityNum || 0 }} 个活动</text>
          <text :class="item.status == 'A' ? 'green' : 'gray'">{{ item.status == 'A' ? '启用' : '停用' }}</text>
        </view>
        <view class="ops">
          <button class="op-btn qr-btn" size="mini" @click="onShowQrCode(item)">二维码</button>
        </view>
      </view>
    </view>
    <view class="empty" v-if="!isLoading && list.length == 0">暂无渠道</view>

    <!-- 二维码弹窗 -->
    <view class="modal-mask" v-if="qrModalVisible" @click="qrModalVisible = false">
      <view class="modal-content" @click.stop>
        <view class="modal-title">渠道二维码 - {{ qrData.channelName || '' }}</view>
        <view class="modal-body">
          <view class="qr-info-row">
            <text class="qr-label">渠道名称：</text>
            <text class="qr-value">{{ qrData.channelName || '-' }}</text>
          </view>
          <view class="qr-info-row">
            <text class="qr-label">渠道编码：</text>
            <text class="qr-value">{{ qrData.channelCode || '-' }}</text>
          </view>
          <view class="qr-info-row">
            <text class="qr-label">小程序路径：</text>
            <text class="qr-value qr-link">{{ qrData.miniAppPath || qrData.url || '-' }}</text>
          </view>
          <image v-if="qrData.qrCodeUrl" class="qr-image" :src="qrData.qrCodeUrl" mode="widthFix"></image>
        </view>
        <view class="modal-footer">
          <button class="modal-btn copy-btn" @click="onCopyQrLink">复制链接</button>
          <button class="modal-btn close-btn" @click="qrModalVisible = false">关闭</button>
        </view>
      </view>
    </view>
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
        form: { id: '', name: '', code: '', status: 'A' },
        qrModalVisible: false,
        qrData: {}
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
      },

      onShowQrCode(item) {
        GrowthApi.channelQrCode({ channelId: item.id, channelCode: item.code }, { load: true })
          .then(result => {
            const data = result.data || {}
            this.qrData = {
              channelName: data.channelName || item.name,
              channelCode: data.channelCode || item.code,
              miniAppPath: data.miniAppPath || data.path || data.url || '',
              qrCodeUrl: data.qrCodeUrl || data.imageUrl || data.imgUrl || ''
            }
            this.qrModalVisible = true
          })
          .catch(() => {
            uni.showToast({ title: '获取二维码失败', icon: 'none' })
          })
      },

      onCopyQrLink() {
        const link = this.qrData.miniAppPath || this.qrData.url || ''
        if (!link) {
          uni.showToast({ title: '暂无可复制的链接', icon: 'none' })
          return
        }
        uni.setClipboardData({
          data: link,
          success: () => {
            uni.showToast({ title: '复制成功', icon: 'none' })
          },
          fail: () => {
            uni.showToast({ title: '复制失败', icon: 'none' })
          }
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
  .main {
    flex: 1;
    min-width: 0;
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
  .right-col {
    flex: none;
    display: flex;
    align-items: center;
  }
  .stat {
    text-align: right;
    font-size: 23rpx;
    color: #8a91a1;
    margin-right: 16rpx;
  }
  .green {
    margin-top: 8rpx;
    color: #18b566;
  }
  .gray {
    margin-top: 8rpx;
    color: #909399;
  }
  .ops {
    flex: none;
  }
  .op-btn {
    margin-left: 0;
    font-size: 22rpx;
    padding: 0 16rpx;
    height: 50rpx;
    line-height: 50rpx;
    color: #fff;
    background: #ff5a66;
    border-radius: 6rpx;
  }
  .empty {
    padding: 80rpx 0;
    text-align: center;
    color: #9aa0ad;
    font-size: 26rpx;
  }

  /* 二维码弹窗 */
  .modal-mask {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
    z-index: 999;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .modal-content {
    width: 600rpx;
    background: #fff;
    border-radius: 16rpx;
    overflow: hidden;
  }
  .modal-title {
    height: 88rpx;
    line-height: 88rpx;
    text-align: center;
    font-size: 30rpx;
    font-weight: bold;
    color: #20263a;
    border-bottom: 1rpx solid #f0f2f6;
  }
  .modal-body {
    padding: 30rpx;
  }
  .qr-info-row {
    display: flex;
    align-items: flex-start;
    margin-bottom: 18rpx;
  }
  .qr-label {
    width: 160rpx;
    font-size: 26rpx;
    color: #7b8190;
    flex: none;
  }
  .qr-value {
    flex: 1;
    font-size: 26rpx;
    color: #20263a;
    word-break: break-all;
  }
  .qr-link {
    color: #ff5a66;
  }
  .qr-image {
    display: block;
    width: 400rpx;
    margin: 24rpx auto 0;
    border-radius: 8rpx;
  }
  .modal-footer {
    display: flex;
    border-top: 1rpx solid #f0f2f6;
  }
  .modal-btn {
    flex: 1;
    height: 88rpx;
    line-height: 88rpx;
    text-align: center;
    font-size: 28rpx;
    background: #fff;
    border: none;
    border-radius: 0;
  }
  .modal-btn::after {
    border: none;
  }
  .copy-btn {
    color: #ff5a66;
    border-right: 1rpx solid #f0f2f6;
  }
  .close-btn {
    color: #7b8190;
  }
</style>
