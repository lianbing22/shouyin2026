<template>
  <view v-if="!isLoading" class="container">

    <view class="header">
      <!-- 订单状态 -->
      <view class="order-status">
        <view class="status-text">
          <text class="status-main" v-if="order.status == OrderStatusEnum.CREATED.value">待支付</text>
          <text class="status-main" v-else-if="order.status == OrderStatusEnum.PAID.value">已支付</text>
          <text class="status-main" v-else-if="order.status == OrderStatusEnum.DELIVERY.value">制作中</text>
          <text class="status-main" v-else-if="order.status == OrderStatusEnum.DELIVERED.value">待取餐</text>
          <text class="status-main" v-else-if="order.status == OrderStatusEnum.RECEIVED.value">已取餐</text>
          <text class="status-main" v-else-if="order.status == OrderStatusEnum.COMPLETE.value">已完成</text>
          <text class="status-main" v-else-if="order.status == OrderStatusEnum.CANCEL.value">已取消</text>
          <text class="status-main" v-else-if="order.status == OrderStatusEnum.REFUND.value">已退款</text>
          <text class="status-sub" v-if="order.status == OrderStatusEnum.DELIVERY.value">美味正在马力全开中</text>
          <text class="status-sub" v-else-if="order.status == OrderStatusEnum.DELIVERED.value">您的订单已制作完成</text>
        </view>
        <view class="verify-code" v-if="order.orderMode == 'oneself' && order.type == 'goods' && order.verifyCode && order.payStatus == 'B' && !order.tableInfo && ( !['C', 'H', 'G'].includes(order.status))">
            <view>提取码：</view>
            <view class="code">{{ order.verifyCode }}</view>
        </view>
      </view>
      <!-- 四步进度条 -->
      <view class="progress-steps" v-if="order.status != 'C' && order.status != 'H' && order.status != 'G'">
        <view class="step-item" :class="{ active: currentStep >= 1, done: currentStep > 1 }">
          <view class="step-icon">📝</view>
          <text class="step-label">已下单</text>
        </view>
        <view class="step-line" :class="{ active: currentStep >= 2 }"></view>
        <view class="step-item" :class="{ active: currentStep >= 2, done: currentStep > 2 }">
          <view class="step-icon">🎂</view>
          <text class="step-label">制作中</text>
        </view>
        <view class="step-line" :class="{ active: currentStep >= 3 }"></view>
        <view class="step-item" :class="{ active: currentStep >= 3, done: currentStep > 3 }">
          <view class="step-icon">📦</view>
          <text class="step-label">待取餐</text>
        </view>
        <view class="step-line" :class="{ active: currentStep >= 4 }"></view>
        <view class="step-item" :class="{ active: currentStep >= 4 }">
          <view class="step-icon">✅</view>
          <text class="step-label">已完成</text>
        </view>
      </view>
    </view>

    <!--订单类型-->
    <view class="order-type">
      <text class="type">{{ order.typeName }}</text>
      <text class="pickup-no">取单号：{{ order.pickupNo }}89</text>
    </view>

    <!-- 快递配送：配送地址 -->
    <view v-if="order.address" class="delivery-address i-card">
      <view class="link-man">
        <text class="name">{{ order.address.name }}</text>
        <text class="phone">{{ order.address.mobile }}</text>
      </view>
      <view class="address">
        <text class="region">{{ order.address.provinceName }}{{ order.address.cityName }}{{ order.address.regionName }}</text>
        <text class="detail">{{ order.address.detail }}</text>
      </view>
    </view>

    <!-- 门店自提：自提地址 -->
    <view v-if="order.orderMode == 'oneself'" class="delivery-address i-card">
      <view class="link-man">
        <text class="type">[门店自提]</text>
      </view>
      <view class="link-man">
        <text class="name">{{ order.storeInfo.name }}</text>
        <text class="phone">{{ order.storeInfo.phone }}</text>
      </view>
      <view class="address">
        <text class="region">{{ order.storeInfo.address }}</text>
      </view>
    </view>

    <!-- 商品列表 -->
    <view class="goods-list i-card" v-if="order.goods.length > 0">
      <view class="goods-item" v-for="(goods, idx) in order.goods" :key="idx">
        <view class="goods-main" v-if="goods.num > 0" @click="handleTargetGoods(goods.goodsId, goods.type)">
          <!-- 商品图片 -->
          <view class="goods-image">
            <image class="image" :src="goods.image" mode="aspectFill"></image>
          </view>
          <!-- 商品信息 -->
          <view class="goods-content">
            <view class="goods-title twolist-hidden"><text>{{goods.name}}</text></view>
            <view class="goods-props clearfix">
              <view class="goods-props-item" v-for="(props, idx) in goods.specList" :key="idx">
                <text>{{ props.specValue }}</text>
              </view>
            </view>
          </view>
          <!-- 交易信息 -->
          <view class="goods-trade">
            <view class="goods-price">
              <text class="unit">￥</text>
              <text class="value">{{ goods.price }}</text>
            </view>
            <view class="goods-num">
              <text>×{{goods.num}}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 订单信息 -->
    <view class="order-info i-card">
      <view class="info-item">
        <view class="item-lable">订单编号</view>
        <view class="item-content">
          <text>{{order.orderSn}}</text>
          <view class="act-copy" @click="handleCopy(order.orderSn)">
            <text>复制</text>
          </view>
        </view>
      </view>
      <view class="info-item">
        <view class="item-lable">下单时间</view>
        <view class="item-content">
          <text>{{order.createTime}}</text>
        </view>
      </view>
      <view class="info-item">
        <view class="item-lable">支付时间</view>
        <view class="item-content">
          <text>{{order.payTime ? order.payTime : '--'}}</text>
        </view>
      </view>
      <view class="info-item" v-if="order.tableInfo">
        <view class="item-lable">用餐桌号</view>
        <view class="item-content">
          <text>{{ order.tableInfo.name }}</text>
        </view>
      </view>
      <view class="info-item" v-if="order.payStatus == 'B'">
        <view class="item-lable">支付方式</view>
        <view class="item-content">
          <text>{{ PayTypeEnum.getNameByValue(order.payType) }}</text>
        </view>
      </view>
      <view class="info-item">
        <view class="item-lable">预计取餐</view>
        <view class="item-content">
          <text>{{order.expectedTime ? order.expectedTime : '下单后20分钟'}}</text>
        </view>
      </view>
      <view class="info-item">
        <view class="item-lable">备注信息</view>
        <view class="item-content">
          <text>{{order.remark ? order.remark : '--'}}</text>
        </view>
      </view>
    </view>

    <!-- 结算信息 -->
    <view class="trade-info i-card">
      <view class="info-item">
        <view class="item-lable">订单金额</view>
        <view class="item-content">
          <text>￥{{(order.amount.toFixed(2))}}</text>
        </view>
      </view>
      <view v-if="order.discount > 0" class="info-item">
        <view class="item-lable">优惠金额</view>
        <view class="item-content">
          <text>-￥{{ order.discount.toFixed(2) }}</text>
        </view>
      </view>
      <view v-if="order.deliveryFee > 0" class="info-item">
        <view class="item-lable">配送费用</view>
        <view class="item-content">
          <text>+￥{{ order.deliveryFee.toFixed(2) }}</text>
        </view>
      </view>
      <view v-if="order.pointAmount > 0" class="info-item">
        <view class="item-lable">积分抵扣</view>
        <view class="item-content">
          <text>-￥{{ order.pointAmount.toFixed(2) }}</text>
        </view>
      </view>
      <view class="divider"></view>
      <view class="trade-total">
        <text class="lable">实付款</text>
        <view class="goods-price">
          <text class="unit">￥</text>
          <text class="value">{{order.payAmount ? order.payAmount.toFixed(2) : '0.00'}}</text>
        </view>
      </view>
    </view>

    <!-- 底部操作按钮 -->
    <view class="footer-fixed" v-if="order.status == OrderStatusEnum.CREATED.value">
      <view class="btn-wrapper">
        <block v-if="payFirst == 'Y' || !order.tableInfo">
          <view class="btn-item" @click="onCancel(order.id)">取消订单</view>
        </block>
        <block v-if="order.tableInfo">
          <view class="btn-item" @click="onContinue(order.id, order.tableInfo.id)">继续点单</view>
        </block>
        <block>
          <view class="btn-item active" @click="onPay(order.id)">去支付</view>
        </block>
      </view>
    </view>

    <!-- 制作中的订单 - 联系服务员 -->
    <view class="footer-fixed" v-if="order.status == OrderStatusEnum.DELIVERY.value">
      <view class="btn-wrapper">
        <view class="btn-item btn-contact" @click="contactService()">
          联系服务员
        </view>
      </view>
    </view>

    <!-- 已支付的订单 -->
    <view class="footer-fixed" v-if="(order.payStatus == OrderStatusEnum.PAID.value) && !order.tableInfo">
      <view class="btn-wrapper">
        <block v-if="!order.refundInfo">
          <view class="btn-item active" @click="handleApplyRefund(order.id)">申请售后</view>
        </block>
        <block v-if="order.refundInfo">
          <view class="btn-item common" @click="handleRefundDetail(order.refundInfo.id)">售后详情</view>
        </block>
      </view>
    </view>

    <view class="footer-fixed" v-if="order.status == OrderStatusEnum.DELIVERED.value">
      <view class="btn-wrapper">
        <block>
          <view class="btn-item active" @click="onReceipt(order.id)">确认取餐</view>
        </block>
      </view>
    </view>

    <!-- 支付方式弹窗 -->
    <u-popup v-model="showPayPopup" mode="bottom" :closeable="true">
      <view class="pay-popup">
        <view class="title">请选择支付方式</view>
        <view class="pop-content">
          <!-- 微信支付 -->
          <view class="pay-item dis-flex flex-x-between" @click="onSelectPayType(PayTypeEnum.WECHAT.value)">
            <view class="item-left dis-flex flex-y-center">
              <view class="item-left_icon wechat">
                <text class="iconfont icon-weixinzhifu"></text>
              </view>
              <view class="item-left_text">
                <text>{{ PayTypeEnum.WECHAT.name }}</text>
              </view>
            </view>
          </view>
          <!-- 余额支付 -->
          <view v-if="order.type != 'recharge' && order.type != 'prestore'" class="pay-item dis-flex flex-x-between" @click="onSelectPayType(PayTypeEnum.BALANCE.value)">
            <view class="item-left dis-flex flex-y-center">
              <view class="item-left_icon balance">
                <text class="iconfont icon-qiandai"></text>
              </view>
              <view class="item-left_text">
                <text>{{ PayTypeEnum.BALANCE.name }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </u-popup>

    <!-- 品牌底部 -->
    <view class="brand-footer" v-if="order.status == OrderStatusEnum.DELIVERY.value">
      <text class="brand-text">Hello Kitty RIDE & DINE</text>
    </view>

    <!-- 快捷导航 -->
    <shortcut/>
  </view>
</template>

<script>
  import {
    DeliveryStatusEnum,
    DeliveryTypeEnum,
    OrderStatusEnum,
    PayStatusEnum,
    PayTypeEnum,
    ReceiptStatusEnum
  } from '@/common/enum/order'
  import * as OrderApi from '@/api/order'
  import { wxPayment } from '@/utils/app'
  import Shortcut from '@/components/shortcut'

  export default {
    components: {
       Shortcut
    },
    data() {
      return {
        // 枚举类
        DeliveryStatusEnum,
        DeliveryTypeEnum,
        OrderStatusEnum,
        PayStatusEnum,
        PayTypeEnum,
        ReceiptStatusEnum,
        // 当前订单ID
        orderId: null,
        // 桌码ID
        tableId: 0,
        // 加载中
        isLoading: true,
        // 当前订单详情
        order: {},
        // 当前设置
        setting: {},
        // 支付方式弹窗
        showPayPopup: false,
        // 刷新页面
        reflash: false,
        payFirst: uni.getStorageSync("payFirst") ? uni.getStorageSync("payFirst") : 'Y'
      }
    },
    computed: {
      // 四步进度条当前步骤
      currentStep() {
        const status = this.order.status;
        if (status === OrderStatusEnum.CREATED.value) return 1;
        if (status === OrderStatusEnum.PAID.value) return 1;
        if (status === OrderStatusEnum.DELIVERY.value) return 2;
        if (status === OrderStatusEnum.DELIVERED.value) return 3;
        if (status === OrderStatusEnum.RECEIVED.value || status === OrderStatusEnum.COMPLETE.value) return 4;
        return 1;
      }
    },

    onLoad({ orderId }) {
      this.orderId = orderId;
      this.tableId = uni.getStorageSync("tableId") ? uni.getStorageSync("tableId") : 0;
    },

    onShow() {
      this.getOrderDetail();
    },

    methods: {

      // 获取当前订单信息
      getOrderDetail() {
        const app = this
        app.isLoading = true
        OrderApi.detail(app.orderId)
          .then(result => {
            app.order = result.data
            app.setting = result.data
            app.isLoading = false
          })
      },

      // 联系服务员
      contactService() {
        const phone = uni.getStorageSync('storePhone')
        if (phone) {
          uni.makePhoneCall({ phoneNumber: phone })
        } else {
          this.$toast('暂无客服电话')
        }
      },

      // 复制指定内容
      handleCopy(value) {
        const app = this
        uni.setClipboardData({
          data: value,
          success() {
            app.$toast('复制成功')
          }
        })
      },

      // 跳转到商品详情页面
      handleTargetGoods(goodsId, type) {
        if (goodsId && parseInt(goodsId) > 0) {
            this.$navTo('pages/goods/detail', { goodsId })
        }
      },

      // 跳转到申请售后页面
      handleApplyRefund(orderId) {
        this.$navTo('pages/refund/apply', { orderId })
      },

      // 售后详情
      handleRefundDetail(refundId) {
        this.$navTo('pages/refund/detail', { refundId })
      },

      // 取消订单
      onCancel() {
        const app = this
        uni.showModal({
          title: '友情提示',
          content: '确认要取消该订单吗？',
          success(o) {
            if (o.confirm) {
              OrderApi.cancel(app.orderId)
                .then(result => {
                  app.$success(result.message);
                  app.getOrderDetail();
                })
            }
          }
        });
      },
      // 继续点单
      onContinue(orderId, tableId) {
         this.$navTo('pages/category/index');
         uni.setStorageSync('orderId', orderId);
         uni.setStorageSync('tableId', tableId);
      },

      // 点击去支付
      onPay() {
        this.showPayPopup = true;
      },

      // 确认取餐
      onReceipt(orderId) {
          const app = this
          uni.showModal({
            title: '友情提示',
            content: '确认已取到餐品了吗？',
            success(o) {
              if (o.confirm) {
                OrderApi.receipt(orderId)
                  .then(result => {
                    app.$success(result.message)
                    app.getOrderDetail()
                  })
              }
            }
          });
       },

      // 选择支付方式
      onSelectPayType(payType) {
        const app = this
        this.showPayPopup = false
        OrderApi.pay(app.orderId, payType)
          .then(result => app.onSubmitCallback(result))
          .catch(err => err)
      },

      // 订单提交成功后回调
      onSubmitCallback(result) {
        const app = this;
        if (!result.data) {
            if (result.message) {
                app.$error(result.message);
            } else {
                app.$error('支付失败');
            }
            return false;
        }

        if (result.data.payType == PayTypeEnum.WECHAT.value) {
            wxPayment(result.data.payment)
              .then(() => {
                app.$success('支付成功');
                setTimeout(() => {
                   app.getOrderDetail();
                }, 1500)
              })
              .catch(err => {
                 app.$error('订单未支付');
              })
              .finally(() => {
                 app.disabled = false;
              })
         }
         if (result.data.payType == PayTypeEnum.BALANCE.value) {
            if (result.data.orderInfo.payStatus == 'B') {
                app.$success('支付成功');
                app.disabled = false;
                setTimeout(() => {
                    app.getOrderDetail();
                }, 1500)
            } else {
                app.$error('支付失败');
            }
         }
      }
    }
  }
</script>

<style>
  page {
    background: #FFF5F8;
  }
</style>
<style lang="scss" scoped>
  .container {
    padding-bottom: 140rpx;
  }

  // 页面顶部 - Hello Kitty 粉色渐变
  .header {
    display: flex;
    flex-direction: column;
    background: linear-gradient(135deg, #FF6B9D, #FF8FB5);
    padding: 40rpx 30rpx 30rpx;

    .order-status {
      display: flex;
      flex-direction: column;
      .status-text {
        display: flex;
        flex-direction: column;
        .status-main {
          color: #fff;
          font-size: 40rpx;
          font-weight: 700;
        }
        .status-sub {
          color: rgba(255,255,255,0.85);
          font-size: 26rpx;
          margin-top: 8rpx;
        }
      }
      .verify-code {
          color: #ffffff;
          margin-top: 16rpx;
          font-size: 28rpx;
          .code {
              font-size: 50rpx;
              color: #fff;
              font-weight: bold;
              background: rgba(255,255,255,0.2);
              padding: 4rpx 16rpx;
              border-radius: 8rpx;
          }
      }
    }

    // 四步进度条
    .progress-steps {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-top: 30rpx;
      padding: 0 10rpx;

      .step-item {
        display: flex;
        flex-direction: column;
        align-items: center;

        .step-icon {
          width: 56rpx;
          height: 56rpx;
          border-radius: 50%;
          background: rgba(255,255,255,0.3);
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 24rpx;
          margin-bottom: 8rpx;
        }

        .step-label {
          font-size: 20rpx;
          color: rgba(255,255,255,0.5);
        }

        &.active {
          .step-icon {
            background: #fff;
            box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.15);
          }
          .step-label {
            color: #fff;
            font-weight: 600;
          }
        }

        &.done {
          .step-icon {
            background: rgba(255,255,255,0.9);
          }
        }
      }

      .step-line {
        flex: 1;
        height: 4rpx;
        background: rgba(255,255,255,0.25);
        margin: 0 8rpx;
        margin-bottom: 32rpx;
        border-radius: 2rpx;

        &.active {
          background: #fff;
        }
      }
    }
  }

  // 通栏卡片
  .i-card {
    background: #fff;
    padding: 24rpx 24rpx;
    width: 94%;
    box-shadow: 0 2rpx 16rpx 0px rgba(0, 0, 0, 0.04);
    margin: 0 auto 20rpx auto;
    border-radius: 16rpx;
  }

  // 订单类型
  .order-type {
    font-weight: bold;
    margin: 20rpx 50rpx;
    color: #2D2D2D;
    .pickup-no {
       float: right;
       color: #999;
       font-weight: 400;
    }
  }

  // 收货地址
  .delivery-address {
    margin-top: 20rpx;

    .link-man {
      line-height: 46rpx;
      color: #2D2D2D;
      .type {
        margin-right: 10rpx;
        font-weight: bold;
        color: #FF6B9D;
      }
      .name {
        margin-right: 10rpx;
        color: #666;
      }
      .phone {
        margin-right: 10rpx;
        color: #666;
      }
    }

    .address {
      margin-top: 12rpx;
      color: #999;
      font-size: 24rpx;

      .detail {
        margin-left: 6rpx;
      }
    }
  }

  // 商品列表
  .goods-list {
    .goods-item {
      margin-bottom: 30rpx;
      border-bottom: #FFF5F8 solid 2rpx;
      padding-bottom: 20rpx;
      &:last-child {
        margin-bottom: 0;
        border-bottom: none;
      }

      .goods-main {
        display: flex;
      }

      .goods-image {
        width: 180rpx;
        height: 160rpx;
        position: relative;
        .image {
          display: block;
          width: 100%;
          height: 100%;
          border-radius: 12rpx;
          object-fit: cover;
        }
      }

      .goods-content {
        flex: 1;
        padding-left: 16rpx;
        padding-top: 16rpx;

        .goods-title {
          font-size: 26rpx;
          max-height: 76rpx;
          color: #2D2D2D;
        }

        .goods-props {
          margin-top: 14rpx;
          height: 40rpx;
          color: #999;
          font-size: 24rpx;
          overflow: hidden;

          .goods-props-item {
            display: inline-block;
            margin-right: 14rpx;
            padding: 4rpx 16rpx;
            border-radius: 12rpx;
            background-color: #FFF5F8;
            width: auto;
            color: #FF6B9D;
          }
        }
      }

      .goods-trade {
        padding-top: 16rpx;
        width: 150rpx;
        text-align: right;
        color: $uni-text-color-grey;
        font-size: 26rpx;

        .goods-price {
          vertical-align: bottom;
          margin-bottom: 16rpx;
          color: #FF6B9D;

          .unit {
            margin-right: -2rpx;
            font-size: 24rpx;
          }
        }
      }
    }
  }

  // 订单信息
  .order-info {
    .info-item {
      display: flex;
      margin-bottom: 24rpx;

      &:last-child {
        margin-bottom: 0;
      }

      .item-lable {
        display: flex;
        align-items: center;
        font-size: 24rpx;
        color: #999;
        margin-right: 30rpx;
        min-width: 130rpx;
      }

      .item-content {
        flex: 1;
        display: flex;
        align-items: center;
        font-size: 26rpx;
        color: #2D2D2D;

        .act-copy {
          margin-left: 20rpx;
          padding: 2rpx 20rpx;
          font-size: 22rpx;
          color: #FF6B9D;
          border: 1rpx solid #FFB8D0;
          border-radius: 16rpx;
        }
      }
    }
  }

  // 交易信息
  .trade-info {
    margin-bottom: 80rpx;
    .info-item {
      display: flex;
      margin-bottom: 24rpx;

      .item-lable {
        font-size: 24rpx;
        color: #999;
        margin-right: 24rpx;
      }

      .item-content {
        flex: 1;
        font-size: 26rpx;
        color: #2D2D2D;
        text-align: right;
      }
    }

    .divider {
      height: 1rpx;
      background: #FFE8F0;
      margin-bottom: 24rpx;
    }

    .trade-total {
      display: flex;
      justify-content: flex-end;

      .goods-price {
        margin-left: 12rpx;
        vertical-align: bottom;
        color: #FF6B9D;

        .unit {
          margin-right: -2rpx;
          font-size: 24rpx;
        }

        .value {
          font-size: 36rpx;
          font-weight: 700;
        }
      }
    }
  }

  /* 底部操作栏 - Hello Kitty 风格 */
  .footer-fixed {
    position: fixed;
    bottom: var(--window-bottom);
    left: 0;
    right: 0;
    height: 180rpx;
    padding-bottom: 30rpx;
    z-index: 11;
    box-shadow: 0 -4rpx 20rpx 0 rgba(255,107,157,0.08);
    background: #fff;
    border-top: 2rpx solid #FFE8F0;

    .btn-wrapper {
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: flex-end;
      padding: 0 30rpx;
    }

    .btn-item {
      min-width: 180rpx;
      border-radius: 44rpx;
      padding: 20rpx 32rpx;
      font-size: 28rpx;
      color: #666;
      text-align: center;
      border: 2rpx solid #eee;
      margin-left: 16rpx;
      &.common {
          color: #fff;
          border: none;
          background: linear-gradient(135deg, #FF6B9D, #FF8FB5);
      }

      &.active {
        color: #fff;
        border: none;
        background: linear-gradient(135deg, #FF6B9D, #FF8FB5);
        box-shadow: 0 4rpx 16rpx rgba(255,107,157,0.3);
        font-weight: 600;
      }

      &.btn-contact {
        color: #fff;
        border: none;
        background: linear-gradient(135deg, #FF6B9D, #FF8FB5);
        box-shadow: 0 4rpx 16rpx rgba(255,107,157,0.3);
        width: 100%;
        margin-left: 0;
      }
    }
  }

  // 弹出层-支付方式
  .pay-popup {
    padding: 25rpx 25rpx 70rpx 25rpx;
    .title {
      font-size: 30rpx;
      margin-bottom: 50rpx;
      font-weight: bold;
      text-align: center;
      color: #2D2D2D;
    }

    .pop-content {
      min-height: 120rpx;
      padding: 0 20rpx;

      .pay-item {
        padding: 30rpx;
        font-size: 30rpx;
        background: #fff;
        border: 1rpx solid #FFE8F0;
        border-radius: 16rpx;
        color: #666;
        margin-bottom: 16rpx;
        text-align: center;

        .item-left_icon {
          margin-right: 20rpx;
          font-size: 48rpx;

          &.wechat {
            color: #00c800;
          }

          &.balance {
            color: #FF6B9D;
          }
        }
      }
    }
  }

  // 品牌底部
  .brand-footer {
    text-align: center;
    padding: 30rpx 0 20rpx;
    .brand-text {
      font-size: 20rpx;
      color: #FFB8D0;
      letter-spacing: 2rpx;
    }
  }
</style>
