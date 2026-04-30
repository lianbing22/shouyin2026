<template>
  <view class="container hk-pay-result">
      <!-- 成功状态 -->
      <view class="result-header">
        <image class="result-icon" src="/static/pay/success.png" mode="aspectFit"></image>
        <text class="result-title">支付成功！</text>
        <text class="result-sub">美味正在马力全开中</text>
      </view>

      <!-- 金额显示 -->
      <view class="amount-section">
        <text class="amount-label">支付金额</text>
        <text class="amount-value">￥{{ amount }}</text>
        <view class="point-info" v-if="point > 0 && amount > 0.1">
          <text class="point-text">使用{{ point }}积分</text>
        </view>
      </view>

      <!-- Hello Kitty 装饰（占位） -->
      <view class="hk-decoration">
        <image class="hk-illustration" src="/static/theme/hk-success.png" mode="aspectFit"></image>
      </view>

      <!-- 三个操作按钮 -->
      <view class="action-section">
        <view class="action-btn btn-primary" @click="viewOrder()">
          <text>查看订单</text>
        </view>
        <view class="action-btn btn-secondary" @click="backToMenu()">
          <text>返回菜单</text>
        </view>
        <view class="action-btn btn-outline" @click="contactService()">
          <text>联系客服</text>
        </view>
      </view>

      <!-- 品牌底部 -->
      <view class="brand-footer">
        <text class="brand-text">Hello Kitty RIDE & DINE</text>
      </view>
  </view>
</template>

<script>
  import * as MessageApi from '@/api/message'
  export default {
    data() {
      return {
        amount: 0,
        point: 0,
        orderId: ''
      }
    },

    onLoad(options) {
      this.amount = options.amount ? options.amount : 0
      this.point = options.point ? options.point : 0
      this.orderId = options.orderId ? options.orderId : ''
    },

    methods: {
      // 查看订单
      viewOrder() {
        if (this.orderId) {
          this.$navTo('pages/order/detail', { orderId: this.orderId })
        } else {
          this.$navTo('pages/order/index')
        }
      },

      // 返回菜单
      backToMenu() {
        const tableId = uni.getStorageSync('tableId')
        if (tableId) {
          this.$navTo('pages/category/index', { tableId })
        } else {
          this.$navTo('pages/category/index')
        }
      },

      // 联系客服（拨打电话占位）
      contactService() {
        const phone = uni.getStorageSync('storePhone')
        if (phone) {
          uni.makePhoneCall({ phoneNumber: phone })
        } else {
          this.$toast('暂无客服电话')
        }
      },

      // 确定返回
      doConfirm() {
          const app = this
          // #ifdef MP-WEIXIN
          MessageApi.getSubTemplate({keys: "balanceChange,pointChange"}).then(result => {
              const templateIds = result.data
              wx.requestSubscribeMessage({tmplIds: templateIds,
              success(res) {
                  console.log("调用成功！")
              }, fail(res) {
                  console.log("调用失败:", res)
              }, complete() {
                  app.$navTo('pages/index/index')
              }})
          })
          // #endif
          // #ifndef MP-WEIXIN
             app.$navTo('pages/index/index')
          // #endif
      }
    }
  }
</script>

<style lang="scss" scoped>
.hk-pay-result {
  min-height: 100vh;
  background: #FFF5F8;
}

// 成功状态头部
.result-header {
  text-align: center;
  padding: 80rpx 30rpx 40rpx;

  .result-icon {
    width: 120rpx;
    height: 120rpx;
    margin-bottom: 20rpx;
  }

  .result-title {
    display: block;
    font-size: 40rpx;
    font-weight: 700;
    color: #2D2D2D;
    margin-bottom: 10rpx;
  }

  .result-sub {
    display: block;
    font-size: 26rpx;
    color: #FF6B9D;
  }
}

// 金额区域
.amount-section {
  text-align: center;
  padding: 20rpx 30rpx 30rpx;

  .amount-label {
    display: block;
    font-size: 24rpx;
    color: #999;
    margin-bottom: 10rpx;
  }

  .amount-value {
    display: block;
    font-size: 64rpx;
    font-weight: 700;
    color: #2D2D2D;
    margin-bottom: 16rpx;
  }

  .point-info {
    .point-text {
      font-size: 26rpx;
      color: #999;
    }
  }
}

// Hello Kitty 装饰图
.hk-decoration {
  display: flex;
  justify-content: center;
  padding: 20rpx 0;

  .hk-illustration {
    width: 400rpx;
    height: 300rpx;
  }
}

// 操作按钮
.action-section {
  padding: 30rpx 40rpx;

  .action-btn {
    width: 100%;
    height: 88rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 44rpx;
    font-size: 30rpx;
    font-weight: 600;
    margin-bottom: 20rpx;

    text {
      font-size: 30rpx;
      font-weight: 600;
    }
  }

  .btn-primary {
    background: linear-gradient(135deg, #FF6B9D, #FF8FB5);
    color: #fff;
    box-shadow: 0 6rpx 20rpx rgba(255,107,157,0.35);
  }

  .btn-secondary {
    background: #fff;
    color: #FF6B9D;
    border: 2rpx solid #FF6B9D;
  }

  .btn-outline {
    background: transparent;
    color: #999;
    border: 2rpx solid #eee;
  }
}

// 品牌底部
.brand-footer {
  text-align: center;
  padding: 40rpx 0;

  .brand-text {
    font-size: 20rpx;
    color: #ccc;
    letter-spacing: 2rpx;
  }
}
</style>
