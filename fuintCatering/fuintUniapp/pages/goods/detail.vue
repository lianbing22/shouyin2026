<template>
  <view v-show="!isLoading" class="container">
    <!-- 商品图片轮播 -->
    <SlideImage v-if="!isLoading" :images="goods.images" />

    <!-- 商品信息 -->
    <view v-if="!isLoading" class="goods-info m-top20">
      <!-- 价格、销量 -->
      <view class="info-item info-item__top dis-flex flex-x-between flex-y-end">
        <view class="block-left dis-flex flex-y-end">
          <text class="floor-price__samll">￥</text>
          <text class="floor-price">{{ goods.price }}</text>
          <text class="original-price">￥{{ goods.linePrice }}</text>
        </view>
        <view class="block-right dis-flex">
          <view class="goods-sales">
            <text>已售{{ goods.initSale }}</text>
          </view>
        </view>
      </view>
      <!-- 标题、分享 -->
      <view class="info-item info-item__name dis-flex flex-y-center">
        <view class="goods-name flex-box">
          <text class="twolist-hidden">{{ goods.name }}</text>
        </view>
        <!-- #ifdef MP-WEIXIN -->
        <view class="goods-share__line"></view>
        <view class="goods-share">
          <button class="share-btn dis-flex flex-dir-column" open-type="share">
            <text class="share__icon iconfont icon-fenxiang-post"></text>
            <text class="f-24">分享</text>
          </button>
        </view>
        <!-- #endif -->
      </view>
      <!-- 商品卖点 -->
      <view v-if="goods.salePoint" class="info-item info-item_selling-point">
        <text>{{ goods.salePoint }}</text>
      </view>
    </view>

    <!-- 酱料/口味选择 - Hello Kitty 风格 -->
    <view v-if="sauceList.length > 0" class="sauce-select">
      <view class="sauce-title">
        <text>选择口味</text>
        <text class="sauce-label">（必选一项）</text>
      </view>
      <view class="sauce-list">
        <view class="sauce-item"
              v-for="(sauce, index) in sauceList"
              :key="index"
              :class="{ selected: selectedSauce === sauce }"
              @click="selectedSauce = sauce">
          <text>{{ sauce }}</text>
        </view>
      </view>
    </view>

    <!-- 可选小料 -->
    <view class="sauce-select">
      <view class="sauce-title">
        <text>可选小料</text>
        <text class="sauce-label">（每日随机 +1元）</text>
      </view>
      <view class="sauce-list">
        <view class="sauce-item"
              v-for="(topping, index) in toppingList"
              :key="index"
              :class="{ selected: selectedToppings.includes(topping) }"
              @click="toggleTopping(topping)">
          <text>{{ topping }}</text>
        </view>
      </view>
    </view>

    <!-- 选择商品规格 -->
    <view v-if="goods.isSingleSpec == 'N'" class="goods-choice b-f" @click="onShowSkuPopup(3)">
      <view class="spec-list">
        <view class="flex-box">
          <text class="col-8">选择：</text>
          <text class="spec-name" v-for="(item, index) in goods.specList" :key="index">{{ item.name }}</text>
        </view>
        <view class="f-26 col-9 t-r">
          <text class="iconfont icon-xiangyoujiantou"></text>
        </view>
      </view>
    </view>

    <!-- 商品SKU弹窗 -->
    <SkuPopup v-if="!isLoading" v-model="showSkuPopup" :skuMode="skuMode" :goods="goods" @addCart="onAddCart"/>

    <!-- 商品描述 -->
    <view v-if="!isLoading" class="goods-content">
      <view class="item-title b-f">
        <text>商品详情</text>
      </view>
      <block v-if="goods.description != ''">
        <view class="goods-content-detail b-f">
          <jyf-parser :html="goods.description"></jyf-parser>
        </view>
      </block>
      <empty v-else tips="亲，暂无商品描述" />
    </view>

    <!-- 品牌底部 -->
    <view class="brand-footer-detail">
      <text class="brand-text">Hello Kitty RIDE & DINE</text>
    </view>

    <!-- 底部选项卡 -->
    <view class="footer-fixed">
      <view class="footer-container">
        <view class="foo-item-fast">
          <view class="fast-item fast-item--home" @click="onTargetHome">
            <view class="fast-icon">
              <text class="iconfont icon-shouye"></text>
            </view>
            <view class="fast-text">
              <text>首页</text>
            </view>
          </view>
          <view class="fast-item fast-item--cart" @click="onTargetCart">
            <view v-if="cartTotal > 0" class="fast-badge fast-badge--fixed">{{ cartTotal > 99 ? '99+' : cartTotal }}</view>
            <view class="fast-icon">
              <text class="iconfont icon-gouwuche"></text>
            </view>
            <view class="fast-text">
              <text>购物车</text>
            </view>
          </view>
        </view>
        <view class="foo-item-btn">
          <view class="btn-wrapper">
            <view class="btn-item btn-item-deputy" @click="onShowSkuPopup(2)">
              <text>加入购物车</text>
            </view>
            <view class="btn-item btn-item-main" @click="onShowSkuPopup(3)">
              <text>立即购买</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <shortcut bottom="200rpx" />
  </view>
</template>

<script>
  import { setCartTabBadge, setCartTotalNum } from '@/utils/app'
  import * as GoodsApi from '@/api/goods'
  import * as CartApi from '@/api/cart'
  import jyfParser from '@/components/jyf-parser/jyf-parser'
  import Shortcut from '@/components/shortcut'
  import SlideImage from './components/SlideImage'
  import SkuPopup from './components/SkuPopup'

  export default {
    components: {
      jyfParser,
      Shortcut,
      SlideImage,
      SkuPopup,
    },
    data() {
      return {
        isLoading: true,
        goodsId: null,
        goods: {},
        cartTotal: 0,
        showSkuPopup: false,
        skuMode: 1,
        sauceList: ['番茄酱', '黑椒酱', '千岛酱', '蜂蜜芥末', '凯撒酱', '甜辣酱'],
        selectedSauce: '',
        toppingList: ['脆啵啵', '红豆', '布丁', '珍珠', '麻薯', '椰果'],
        selectedToppings: []
      }
    },

    onLoad(options) {
      this.goodsId = parseInt(options.goodsId)
      this.onRefreshPage()
    },

    methods: {
      onRefreshPage() {
        const app = this
        app.isLoading = true
        Promise.all([app.getGoodsDetail(), app.getCartTotal()])
          .finally(() => app.isLoading = false)
      },

      getGoodsDetail() {
        const app = this
        return new Promise((resolve, reject) => {
          GoodsApi.detail(app.goodsId)
            .then(result => {
                const goodsData = result.data;
                if (goodsData.skuList) {
                    goodsData.skuList.forEach(function(sku, index) {
                       goodsData.skuList[index].specIds = sku.specIds.split('-');
                       goodsData.skuList[index].skuId = sku.id;
                    })
                }
                app.goods = goodsData;
                app.skuMode = 3;
                resolve(result);
            })
            .catch(err => reject(err))
        })
      },

      getCartTotal() {
        const app = this
        return new Promise((resolve, reject) => {
          CartApi.list()
            .then(result => {
              app.cartTotal = result.data.totalNum;
              setCartTotalNum(app.cartTotal);
              setCartTabBadge();
              resolve(result);
            })
            .catch(err => reject(err));
        })
      },

      toggleTopping(topping) {
        const index = this.selectedToppings.indexOf(topping);
        if (index > -1) {
          this.selectedToppings.splice(index, 1);
        } else {
          this.selectedToppings.push(topping);
        }
      },

      onAddCart() {
         this.$toast("添加购物车成功");
         this.getCartTotal();
      },

      onShowSkuPopup(skuMode = 1) {
        this.skuMode = skuMode;
        this.showSkuPopup = !this.showSkuPopup;
      },

      onTargetHome(e) {
        this.$navTo('pages/index/index');
      },

      onTargetCart() {
        this.$navTo('pages/cart/index')
      }
    },

    onShareAppMessage() {
      const app = this
      const params = app.$getShareUrlParams({
          goodsId: app.goodsId,
      })
      return {
        title: app.goods.name,
        imageUrl: app.goods.images[0],
        path: `/pages/goods/detail?${params}`
      }
    },

    onShareTimeline() {
      const app = this
      const params = app.$getShareUrlParams({
          goodsId: app.goodsId,
      })
      return {
        title: app.goods.name,
        imageUrl: app.goods.images[0],
        path: `/pages/goods/detail?${params}`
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
  @import "./detail.scss";

  .brand-footer-detail {
    text-align: center;
    padding: 30rpx 0 20rpx;
    .brand-text {
      font-size: 20rpx;
      color: #FFB8D0;
      letter-spacing: 2rpx;
    }
  }
</style>
