<template>
  <view class="poster-page">
    <!-- 海报预览 -->
    <view class="poster-preview">
      <canvas canvas-id="sharePoster" id="sharePoster"
        :style="{ width: posterWidth + 'px', height: posterHeight + 'px' }"
        class="poster-canvas"></canvas>
    </view>

    <!-- 底部操作 -->
    <view class="poster-actions">
      <view class="action-btn save-btn" @click="savePoster">
        <text class="btn-icon">📥</text>
        <text class="btn-text">保存到相册</text>
      </view>
      <view class="action-btn share-btn" @click="sharePoster">
        <text class="btn-icon">📤</text>
        <text class="btn-text">分享给朋友</text>
      </view>
    </view>
  </view>
</template>

<script>
import * as GrowthApi from '@/api/growth'
import { formatDate, activityTimeText } from '@/utils/growth'

export default {
  data() {
    return {
      activityId: '',
      activity: {},
      shareInfo: {},
      posterWidth: 300,
      posterHeight: 450,
      posterTempPath: ''
    }
  },
  onLoad(options) {
    this.activityId = options.activityId || ''
    if (!this.activityId) {
      uni.showToast({ title: '缺少活动参数', icon: 'none' })
      setTimeout(() => { uni.navigateBack() }, 1500)
      return
    }
    this.loadShareInfo()
  },
  methods: {
    loadShareInfo() {
      uni.showLoading({ title: '生成海报中...' })
      Promise.all([
        GrowthApi.shareInfo({ activityId: this.activityId }, { load: false }).catch(() => ({})),
        GrowthApi.activityDetail({ activityId: this.activityId }, { load: false }).catch(() => ({}))
      ]).then(([shareRes, detailRes]) => {
        this.shareInfo = shareRes.data || {}
        this.activity = detailRes.data || {}
        this.drawPoster()
      })
    },
    drawPoster() {
      const ctx = uni.createCanvasContext('sharePoster', this)
      const w = this.posterWidth
      const h = this.posterHeight

      // 绘制粉色渐变背景
      const gradient = ctx.createLinearGradient(0, 0, w, h)
      gradient.addColorStop(0, '#FF6B9D')
      gradient.addColorStop(0.5, '#FF8FB5')
      gradient.addColorStop(1, '#FFB8D0')
      ctx.fillStyle = gradient
      ctx.fillRect(0, 0, w, h)

      // 绘制装饰圆形
      ctx.beginPath()
      ctx.arc(w - 40, 60, 50, 0, Math.PI * 2)
      ctx.fillStyle = 'rgba(255,255,255,0.15)'
      ctx.fill()

      ctx.beginPath()
      ctx.arc(30, h - 100, 40, 0, Math.PI * 2)
      ctx.fillStyle = 'rgba(255,255,255,0.1)'
      ctx.fill()

      // 品牌标识
      ctx.fillStyle = '#fff'
      ctx.font = 'bold 14px sans-serif'
      ctx.fillText('Hello Kitty RIDE & DINE', 20, 40)

      // 分隔线
      ctx.beginPath()
      ctx.moveTo(20, 55)
      ctx.lineTo(w - 20, 55)
      ctx.strokeStyle = 'rgba(255,255,255,0.3)'
      ctx.lineWidth = 1
      ctx.stroke()

      // 活动标题
      const title = this.activity.title || this.activity.name || '奶茶福利活动'
      ctx.fillStyle = '#fff'
      ctx.font = 'bold 20px sans-serif'
      ctx.fillText(title.length > 14 ? title.substring(0, 14) + '...' : title, 20, 90)

      // 活动描述
      const desc = this.activity.description || this.activity.subTitle || '参与活动领取专属福利'
      ctx.fillStyle = 'rgba(255,255,255,0.9)'
      ctx.font = '12px sans-serif'
      ctx.fillText(desc.length > 20 ? desc.substring(0, 20) + '...' : desc, 20, 115)

      // 活动时间
      const timeText = activityTimeText(this.activity)
      ctx.fillStyle = 'rgba(255,255,255,0.7)'
      ctx.font = '11px sans-serif'
      ctx.fillText(timeText.length > 22 ? timeText.substring(0, 22) + '...' : timeText, 20, 140)

      // 白色卡片区域 - 小程序码区域
      const cardX = 30
      const cardY = 170
      const cardW = w - 60
      const cardH = 160
      ctx.beginPath()
      ctx.roundRect(cardX, cardY, cardW, cardH, 12)
      ctx.fillStyle = '#fff'
      ctx.fill()

      // 卡片标题
      ctx.fillStyle = '#333'
      ctx.font = 'bold 14px sans-serif'
      ctx.fillText('扫码参与活动', cardX + 20, cardY + 30)

      // 小程序码占位区域
      const qrX = cardX + 20
      const qrY = cardY + 50
      const qrSize = 90

      // 小程序码背景框
      ctx.beginPath()
      ctx.roundRect(qrX, qrY, qrSize, qrSize, 8)
      ctx.fillStyle = '#FFF5F8'
      ctx.fill()
      ctx.strokeStyle = '#FFB8D0'
      ctx.lineWidth = 1
      ctx.stroke()

      // 如果有小程序码URL，绘制文字
      if (this.shareInfo.qrCodeUrl) {
        ctx.fillStyle = '#999'
        ctx.font = '9px sans-serif'
        ctx.fillText('小程序码', qrX + 10, qrY + 45)
        ctx.fillText('(图片加载中)', qrX + 5, qrY + 60)
      } else {
        ctx.fillStyle = '#ccc'
        ctx.font = '10px sans-serif'
        ctx.fillText('扫码参与', qrX + 15, qrY + 40)
        ctx.fillText('领取福利', qrX + 18, qrY + 58)
      }

      // 右侧提示文字
      const tipX = qrX + qrSize + 20
      ctx.fillStyle = '#FF6B9D'
      ctx.font = 'bold 13px sans-serif'
      ctx.fillText('长按识别', tipX, qrY + 30)
      ctx.fillStyle = '#999'
      ctx.font = '11px sans-serif'
      ctx.fillText('或微信搜索', tipX, qrY + 55)
      ctx.fillText('小程序领取', tipX, qrY + 75)

      // 邀请人信息
      ctx.fillStyle = 'rgba(255,255,255,0.8)'
      ctx.font = '10px sans-serif'
      const userId = uni.getStorageSync('userId') || ''
      const inviteText = userId ? `邀请人ID: ${userId}` : '来自朋友的分享'
      ctx.fillText(inviteText, 20, cardY + cardH + 30)

      // 底部品牌标识
      ctx.fillStyle = 'rgba(255,255,255,0.6)'
      ctx.font = '9px sans-serif'
      ctx.fillText('- Hello Kitty RIDE & DINE -', 20, h - 20)

      // 绘制
      ctx.draw(false, () => {
        setTimeout(() => {
          this.canvasToTempFile()
          uni.hideLoading()
        }, 500)
      })
    },
    canvasToTempFile() {
      // #ifdef H5
      // H5端使用canvas的toDataURL
      const canvas = document.getElementById('sharePoster')
      if (canvas) {
        this.posterTempPath = canvas.toDataURL('image/png')
      }
      // #endif
      // #ifndef H5
      uni.canvasToTempFilePath({
        canvasId: 'sharePoster',
        width: this.posterWidth,
        height: this.posterHeight,
        destWidth: this.posterWidth * 2,
        destHeight: this.posterHeight * 2,
        success: (res) => {
          this.posterTempPath = res.tempFilePath
        },
        fail: () => {
          uni.showToast({ title: '海报生成失败', icon: 'none' })
        }
      }, this)
      // #endif
    },
    savePoster() {
      if (!this.posterTempPath) {
        uni.showToast({ title: '海报生成中，请稍候', icon: 'none' })
        return
      }
      // #ifdef H5
      // H5端下载
      const link = document.createElement('a')
      link.href = this.posterTempPath
      link.download = 'share-poster.png'
      link.click()
      uni.showToast({ title: '已保存', icon: 'success' })
      // #endif
      // #ifndef H5
      uni.saveImageToPhotosAlbum({
        filePath: this.posterTempPath,
        success: () => {
          uni.showToast({ title: '已保存到相册', icon: 'success' })
        },
        fail: (err) => {
          if (err.errMsg && err.errMsg.indexOf('auth') > -1) {
            uni.showModal({
              title: '提示',
              content: '需要您授权保存到相册',
              success: (res) => {
                if (res.confirm) {
                  uni.openSetting()
                }
              }
            })
          } else {
            uni.showToast({ title: '保存失败', icon: 'none' })
          }
        }
      })
      // #endif
    },
    sharePoster() {
      // #ifdef MP-WEIXIN
      // 微信小程序直接触发分享
      // 由于 open-type="share" 只能用在 button 上，这里用返回让详情页分享
      uni.showToast({ title: '请点击右上角分享', icon: 'none' })
      // #endif
      // #ifdef H5
      if (this.posterTempPath) {
        this.savePoster()
      }
      // #endif
      // #ifndef MP-WEIXIN || H5
      uni.showToast({ title: '请截图分享给好友', icon: 'none' })
      // #endif
    }
  },
  onShareAppMessage() {
    return {
      title: this.activity.shareTitle || this.activity.title || 'Hello Kitty 奶茶福利',
      path: `/pages/growth/detail?activityId=${this.activityId}`
    }
  }
}
</script>

<style scoped>
.poster-page {
  min-height: 100vh;
  background: #FFF5F8;
  display: flex;
  flex-direction: column;
}

.poster-preview {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx;
}

.poster-canvas {
  border-radius: 16rpx;
  box-shadow: 0 4rpx 20rpx rgba(255,107,157,0.2);
}

.poster-actions {
  display: flex;
  gap: 20rpx;
  padding: 24rpx;
  background: #fff;
  box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.06);
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 88rpx;
  border-radius: 44rpx;
}

.save-btn {
  border: 1rpx solid #FFB8D0;
  background: #fff;
}

.share-btn {
  background: linear-gradient(135deg, #FF6B9D, #FF8FB5);
}

.btn-icon {
  font-size: 32rpx;
  margin-right: 8rpx;
}

.btn-text {
  font-size: 28rpx;
  color: #333;
}

.share-btn .btn-text {
  color: #fff;
}
</style>
