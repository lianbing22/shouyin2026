<template>
  <view class="container hk-home">
      <empty v-if="!storeInfo" :isLoading="isLoading" tips="数据加载中..."></empty>
      <block v-if="storeInfo">
          <!-- 品牌 Banner 头图 -->
          <view class="brand-banner">
            <image class="brand-img" src="/static/theme/hk-banner.png" mode="aspectFill"></image>
            <view class="brand-overlay">
              <text class="brand-title">Hello Kitty RIDE & DINE</text>
              <text class="brand-sub">美味正在马力全开中</text>
            </view>
          </view>

          <!-- 用户信息栏 -->
          <view class="user-bar">
            <view class="user-left" @click="goLoginOrCode">
              <image class="avatar" :src="userInfo && userInfo.avatar ? userInfo.avatar : '/static/default-avatar.png'"></image>
              <view class="user-info">
                <text class="user-name">{{ userInfo && userInfo.id ? userInfo.nickName || '会员' : 'Hi，你好！' }}</text>
                <text class="user-tip" v-if="!userInfo || !userInfo.id">点击登录享优惠</text>
                <text class="user-tip" v-else>余额：¥{{ userInfo.balance }} | 积分：{{ userInfo.point }}</text>
              </view>
            </view>
            <view class="table-badge" v-if="tableInfo">
              <text class="table-icon">🪑</text>
              <text class="table-name">{{ tableInfo.name }}</text>
            </view>
          </view>

          <!-- 开始点餐按钮 -->
          <view class="start-order-section">
            <view class="start-btn" @click="goOrder">
              <text class="start-icon">🍜</text>
              <text class="start-text">开始点餐</text>
              <text class="start-arrow">></text>
            </view>
          </view>

          <!-- 福利入口 -->
          <view class="welfare-entry" @tap="goWelfare">
            <view class="welfare-icon-wrap">
              <text class="welfare-icon">🎁</text>
            </view>
            <view class="welfare-text">
              <text class="welfare-title">领福利赚奖励</text>
              <text class="welfare-desc">集章领券 · 邀请有礼 · 会员专享</text>
            </view>
            <text class="welfare-arrow">›</text>
          </view>

          <!-- 快捷导航 -->
          <view class="quick-nav" v-if="navigation.length > 0">
            <view class="nav-item" v-for="(item, index) in navigation" :key="index" @click.stop="goUrl(item.url)">
              <image class="nav-icon" :src="item.iconUrl" mode="aspectFit"></image>
              <text class="nav-title">{{ item.name }}</text>
            </view>
          </view>

          <!-- 广告位 -->
          <view class="ads-section" v-if="ads.length > 0">
            <view class="ads-item" v-for="(item, index) in ads" :key="index" @click="goUrl(item.url)">
              <image class="ads-img" :src="item.image" mode="aspectFill"></image>
            </view>
          </view>

          <!-- 品牌底部标识 -->
          <view class="brand-footer">
            <text class="brand-logo-text">Hello Kitty RIDE & DINE</text>
          </view>
      </block>
  </view>
</template>

<script>
  import { setCartTabBadge, showMessage } from '@/utils/app'
  import Empty from '@/components/empty'
  import * as settingApi from '@/api/setting'
  import * as Api from '@/api/page'
  import * as UserApi from '@/api/user'
  import MescrollCompMixin from "@/components/mescroll-uni/mixins/mescroll-comp.js";

  const App = getApp()

  export default {
    mixins: [MescrollCompMixin],
    components: {
       Empty,
    },
    data() {
      return {
        banner: [],
        ads: [],
        storeInfo: null,
        userInfo: {},
        isReflash: false,
        isLoading: false,
        navigation: [],
        tableInfo: null
      }
    },

    onLoad({ storeId }) {
      storeId = storeId ? parseInt(storeId) : 0;
      if (storeId > 0) {
          uni.setStorageSync('storeId', storeId);
          uni.setStorageSync("reflashHomeData", true);
      } else {
          this.getPageData();
      }
    },

    onShow() {
      const app = this;
      showMessage();
      setCartTabBadge();
      app.onGetStoreInfo();
      app.getUserInfo();
      uni.getLocation({
          type: 'gcj02',
          success(res){
              uni.setStorageSync('latitude', res.latitude);
              uni.setStorageSync('longitude', res.longitude);
              app.onGetStoreInfo();
          },
          fail(e) {
             // empty
          }
      })
    },

    methods: {
        getPageData(callback) {
          const app = this;
          Api.home()
            .then(result => {
                 app.banner = result.data.banner;
                 app.ads = result.data.ads;
                 app.navigation = result.data.navigation;
                 uni.removeStorageSync("reflashHomeData");
                 app.isReflash = false;
            })
            .finally(() => callback && callback())
        },

        getUserInfo() {
          const app = this;
          UserApi.info()
            .then(result => {
              app.userInfo = result.data.userInfo ? result.data.userInfo : {};
            })
        },

        goLoginOrCode() {
          if (this.userInfo && this.userInfo.id) {
            this.$navTo('pages/user/code', { userId: this.userInfo.id })
          } else {
            this.$navTo('pages/login/index')
          }
        },

        goOrder() {
          const tableId = uni.getStorageSync('tableId');
          if (tableId) {
            this.$navTo('pages/category/index', { tableId });
          } else {
            this.$navTo('pages/category/index');
          }
        },

        goUrl(url) {
          this.$navTo(url);
        },

        goWelfare() {
          this.$navTo('pages/growth/index');
        },

        onPullDownRefresh() {
          this.getUserInfo();
          this.getPageData(() => {
             uni.stopPullDownRefresh()
          })
        },

        onGetStoreInfo() {
           const app = this;
           settingApi.systemConfig()
            .then(result => {
                app.storeInfo = result.data.storeInfo;
                app.tableInfo = result.data.tableInfo;
                if (app.storeInfo) {
                    uni.setStorageSync("storeId", app.storeInfo.id);
                    uni.setStorageSync("merchantNo", app.storeInfo.merchantNo);
                    let isReflash = uni.getStorageSync("reflashHomeData");
                    app.isReflash = isReflash;
                    if (isReflash === true) {
                        app.getPageData();
                    }
                }
            })
        }
    },

    onShareAppMessage() {
      const app = this
      return {
         title: "Hello Kitty 点餐系统",
         path: "/pages/index/index?" + app.$getShareUrlParams()
      }
    },

    onShareTimeline() {
      const app = this
      const { page } = app
      return {
        title: page.params.share_title,
        path: "/pages/index/index?" + app.$getShareUrlParams()
      }
    }

  }
</script>

<style lang="scss" scoped>
.hk-home {
  min-height: 100vh;
  background: #FFF5F8;
}

/* 品牌 Banner */
.brand-banner {
  position: relative;
  width: 100%;
  height: 480rpx;
  overflow: hidden;

  .brand-img {
    width: 100%;
    height: 100%;
  }

  .brand-overlay {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    padding: 30rpx;
    background: linear-gradient(to top, rgba(255,107,157,0.9), transparent);

    .brand-title {
      display: block;
      font-size: 28rpx;
      color: #fff;
      font-weight: 600;
      letter-spacing: 2rpx;
    }

    .brand-sub {
      display: block;
      font-size: 22rpx;
      color: rgba(255,255,255,0.85);
      margin-top: 6rpx;
    }
  }
}

/* 用户信息栏 */
.user-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: -40rpx 20rpx 0;
  padding: 24rpx;
  background: #fff;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 20rpx rgba(255,107,157,0.15);
  position: relative;
  z-index: 2;

  .user-left {
    display: flex;
    align-items: center;
    flex: 1;

    .avatar {
      width: 80rpx;
      height: 80rpx;
      border-radius: 50%;
      border: 3rpx solid #FFB8D0;
    }

    .user-info {
      margin-left: 16rpx;

      .user-name {
        display: block;
        font-size: 30rpx;
        font-weight: 600;
        color: #2D2D2D;
      }

      .user-tip {
        display: block;
        font-size: 22rpx;
        color: #999;
        margin-top: 4rpx;
      }
    }
  }

  .table-badge {
    display: flex;
    align-items: center;
    padding: 10rpx 20rpx;
    background: #FF6B9D;
    border-radius: 30rpx;

    .table-icon {
      font-size: 24rpx;
      margin-right: 6rpx;
    }

    .table-name {
      font-size: 24rpx;
      color: #fff;
      font-weight: 500;
    }
  }
}

/* 开始点餐按钮 */
.start-order-section {
  padding: 30rpx 20rpx 10rpx;

  .start-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 30rpx 0;
    background: linear-gradient(135deg, #FF6B9D, #FF8FB5);
    border-radius: 20rpx;
    box-shadow: 0 8rpx 24rpx rgba(255,107,157,0.35);

    .start-icon {
      font-size: 40rpx;
      margin-right: 12rpx;
    }

    .start-text {
      font-size: 34rpx;
      font-weight: 700;
      color: #fff;
      letter-spacing: 4rpx;
    }

    .start-arrow {
      font-size: 30rpx;
      color: rgba(255,255,255,0.8);
      margin-left: 12rpx;
    }
  }
}

/* 福利入口 */
.welfare-entry {
  display: flex;
  align-items: center;
  margin: 0 20rpx 10rpx;
  padding: 24rpx 30rpx;
  background: linear-gradient(135deg, #FF6B9D, #FFB8D0);
  border-radius: 20rpx;
  box-shadow: 0 6rpx 20rpx rgba(255,107,157,0.25);

  .welfare-icon-wrap {
    width: 80rpx;
    height: 80rpx;
    border-radius: 50%;
    background: rgba(255,255,255,0.3);
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .welfare-icon {
    font-size: 40rpx;
  }

  .welfare-text {
    flex: 1;
    margin-left: 20rpx;

    .welfare-title {
      display: block;
      font-size: 30rpx;
      font-weight: 700;
      color: #fff;
    }

    .welfare-desc {
      display: block;
      font-size: 22rpx;
      color: rgba(255,255,255,0.85);
      margin-top: 4rpx;
    }
  }

  .welfare-arrow {
    font-size: 36rpx;
    color: rgba(255,255,255,0.8);
    font-weight: bold;
  }
}

/* 快捷导航 */
.quick-nav {
  display: flex;
  justify-content: space-around;
  padding: 20rpx;
  margin: 10rpx 20rpx;
  background: #fff;
  border-radius: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);

  .nav-item {
    display: flex;
    flex-direction: column;
    align-items: center;

    .nav-icon {
      width: 72rpx;
      height: 72rpx;
      border-radius: 50%;
      background: #FFF5F8;
      padding: 10rpx;
      border: 2rpx solid #FFB8D0;
    }

    .nav-title {
      font-size: 22rpx;
      color: #666;
      margin-top: 10rpx;
    }
  }
}

/* 广告位 */
.ads-section {
  padding: 0 20rpx;
  margin-top: 20rpx;

  .ads-item {
    margin-bottom: 16rpx;
    border-radius: 16rpx;
    overflow: hidden;

    .ads-img {
      width: 100%;
      height: 240rpx;
      border-radius: 16rpx;
    }
  }
}

/* 品牌底部 */
.brand-footer {
  text-align: center;
  padding: 40rpx 0 60rpx;

  .brand-logo-text {
    font-size: 20rpx;
    color: #ccc;
    letter-spacing: 2rpx;
  }
}
</style>
