<template>
  <view class="container">
    <!-- 页面顶部 -->
    <view v-if="list.length" class="head-info">
      <view class="cart-total">
        <text>共</text>
        <text class="active">{{ total }}</text>
        <text>件商品</text>
      </view>
      <view class="cart-edit" @click="handleToggleMode">
        <view v-if="mode == 'normal'" class="normal">
          <text class="icon iconfont icon-bianji"></text>
          <text>编辑</text>
        </view>
        <view v-if="mode == 'edit'" class="edit">
          <text>完成</text>
        </view>
      </view>
    </view>

    <!-- 购物车商品列表 - 按分区显示 -->
    <view v-if="list.length" class="cart-list">
      <!-- 餐品分区 -->
      <view v-if="mainGoods.length" class="cart-section">
        <view class="section-title">
          <text class="section-icon">🍽️</text>
          <text class="section-name">餐品</text>
          <text class="section-count">{{ mainGoods.length }}件</text>
        </view>
        <view class="cart-item" v-for="(item, index) in mainGoods" :key="'m'+index" @click="onTargetGoods(item.goodsId)">
          <label class="item-radio" @click.stop="handleCheckItem(item.id)">
            <radio class="radio" color="#FF6B9D" :checked="inArray(item.id, checkedIds)" />
          </label>
          <view class="goods-image">
            <image class="image" :src="item.goodsInfo.logo"></image>
          </view>
          <view class="item-content">
            <view class="goods-title twolist-hidden"><text>{{ item.goodsInfo.name }}</text></view>
            <view class="goods-props clearfix">
              <view class="goods-props-item" v-for="(spec, idx) in item.specList" :key="idx">
                <text>{{ spec.specValue }}</text>
              </view>
            </view>
            <view class="item-foot">
              <view class="goods-price">
                <text class="unit">￥</text>
                <text class="value">{{ item.goodsInfo.price }}</text>
              </view>
              <view class="stepper">
                <u-number-box :min="1" :value="item.num" @change="onChangeStepper($event, item)" />
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 饮品甜品分区 -->
      <view v-if="drinkGoods.length" class="cart-section">
        <view class="section-title">
          <text class="section-icon">🧋</text>
          <text class="section-name">饮品甜品</text>
          <text class="section-count">{{ drinkGoods.length }}件</text>
        </view>
        <view class="cart-item" v-for="(item, index) in drinkGoods" :key="'d'+index" @click="onTargetGoods(item.goodsId)">
          <label class="item-radio" @click.stop="handleCheckItem(item.id)">
            <radio class="radio" color="#FF6B9D" :checked="inArray(item.id, checkedIds)" />
          </label>
          <view class="goods-image">
            <image class="image" :src="item.goodsInfo.logo"></image>
          </view>
          <view class="item-content">
            <view class="goods-title twolist-hidden"><text>{{ item.goodsInfo.name }}</text></view>
            <view class="goods-props clearfix">
              <view class="goods-props-item" v-for="(spec, idx) in item.specList" :key="idx">
                <text>{{ spec.specValue }}</text>
              </view>
            </view>
            <view class="item-foot">
              <view class="goods-price">
                <text class="unit">￥</text>
                <text class="value">{{ item.goodsInfo.price }}</text>
              </view>
              <view class="stepper">
                <u-number-box :min="1" :value="item.num" @change="onChangeStepper($event, item)" />
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 推荐加购分区 -->
      <view class="cart-section recommend-section">
        <view class="section-title">
          <text class="section-icon">⭐</text>
          <text class="section-name">推荐加购</text>
          <text class="section-count">每日随机 +1元</text>
        </view>
        <view class="recommend-list">
          <view class="recommend-item" v-for="(item, index) in recommendList" :key="'r'+index" @click="addRecommend(item)">
            <view class="recommend-info">
              <text class="recommend-name">{{ item.name }}</text>
              <text class="recommend-price">+￥1</text>
            </view>
            <view class="recommend-add" :class="{ added: item.added }">
              <text>{{ item.added ? '已加' : '加购' }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 未分区商品（兜底） -->
      <view v-if="unclassifiedGoods.length" class="cart-section">
        <view class="section-title">
          <text class="section-icon">🛒</text>
          <text class="section-name">其他</text>
          <text class="section-count">{{ unclassifiedGoods.length }}件</text>
        </view>
        <view class="cart-item" v-for="(item, index) in unclassifiedGoods" :key="'u'+index" @click="onTargetGoods(item.goodsId)">
          <label class="item-radio" @click.stop="handleCheckItem(item.id)">
            <radio class="radio" color="#FF6B9D" :checked="inArray(item.id, checkedIds)" />
          </label>
          <view class="goods-image">
            <image class="image" :src="item.goodsInfo.logo"></image>
          </view>
          <view class="item-content">
            <view class="goods-title twolist-hidden"><text>{{ item.goodsInfo.name }}</text></view>
            <view class="goods-props clearfix">
              <view class="goods-props-item" v-for="(spec, idx) in item.specList" :key="idx">
                <text>{{ spec.specValue }}</text>
              </view>
            </view>
            <view class="item-foot">
              <view class="goods-price">
                <text class="unit">￥</text>
                <text class="value">{{ item.goodsInfo.price }}</text>
              </view>
              <view class="stepper">
                <u-number-box :min="1" :value="item.num" @change="onChangeStepper($event, item)" />
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 购物车数据为空 -->
    <empty v-if="!list.length" :isLoading="isLoading" :custom-style="{ padding: '180rpx 50rpx' }" tips="您没有待结算商品, 快去逛逛吧">
      <view slot="slot" class="empty-ipt" @click="onTargetIndex">
        <text>去逛逛</text>
      </view>
    </empty>

    <!-- 底部操作栏 -->
    <view v-if="list.length" class="footer-fixed">
      <label class="all-radio" @click="handleCheckAll">
        <radio class="radio" color="#FF6B9D" :checked="checkedIds.length > 0 && checkedIds.length === list.length" />
        <text>全选</text>
      </label>
      <view class="total-info">
        <text>合计：</text>
        <view class="goods-price">
          <text class="unit">￥</text>
          <text class="value">{{ totalPrice }}</text>
        </view>
      </view>
      <view class="cart-action">
        <view class="btn-wrapper">
          <view v-if="mode == 'normal'" class="btn-item btn-main" :class="{ disabled: checkedIds.join() == '' }"
            @click="handleOrder()">
            <text>确认结算 {{ checkedIds.length > 0 ? `(${checkedIds.length})` : '' }}</text>
          </view>
          <view v-if="mode == 'edit'" class="btn-item btn-main" :class="{ disabled: !checkedIds.length }"
            @click="handleDelete()">
            <text>删除</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
  import { inArray, arrayIntersect, debounce } from '@/utils/util'
  import { checkLogin, setCartTotalNum, setCartTabBadge } from '@/utils/app'
  import * as CartApi from '@/api/cart'
  import Empty from '@/components/empty'
  const CartIdsIndex = 'CartIds'
  export default {
    components: {
      Empty
    },
    data() {
      return {
        inArray,
        isLoading: true,
        mode: 'normal',
        list: [],
        total: 0,
        checkedIds: [],
        totalPrice: '0.00',
        // 推荐加购列表
        recommendList: [
          { name: '脆啵啵', added: false },
          { name: '红豆', added: false },
          { name: '布丁', added: false },
          { name: '珍珠', added: false },
          { name: '麻薯', added: false },
          { name: '椰果', added: false }
        ]
      }
    },
    computed: {
      // 按分类分组
      mainGoods() {
        return this.list.filter(item => {
          const name = item.goodsInfo && item.goodsInfo.name;
          return name && !name.includes('茶') && !name.includes('奶茶') && !name.includes('咖啡') && !name.includes('果汁') && !name.includes('柠檬') && !name.includes('可乐') && !name.includes('雪碧');
        });
      },
      drinkGoods() {
        return this.list.filter(item => {
          const name = item.goodsInfo && item.goodsInfo.name;
          return name && (name.includes('茶') || name.includes('奶茶') || name.includes('咖啡') || name.includes('果汁') || name.includes('柠檬') || name.includes('可乐') || name.includes('雪碧'));
        });
      },
      unclassifiedGoods() {
        const mainIds = this.mainGoods.map(i => i.id);
        const drinkIds = this.drinkGoods.map(i => i.id);
        return this.list.filter(item => !mainIds.includes(item.id) && !drinkIds.includes(item.id));
      }
    },
    watch: {
      checkedIds: {
        handler(val) {
          this.onCalcTotalPrice()
          uni.setStorageSync(CartIdsIndex, val)
        },
        immediate: false
      },
      total(val) {
        setCartTotalNum(val)
        setCartTabBadge()
      }
    },

    onShow(options) {
      checkLogin() ? this.getCartList() : this.isLoading = false
      this.checkedIds = uni.getStorageSync(CartIdsIndex)
    },

    methods: {
      onCalcTotalPrice() {
        const app = this
        const checkedList = app.list.filter(item => inArray(item.id, app.checkedIds))
        let tempPrice = 0;
        checkedList.forEach(item => {
          const unitPrice = item.goodsInfo.price * 100
          tempPrice += unitPrice * item.num
        })
        // 加上推荐加购
        const addedCount = app.recommendList.filter(t => t.added).length;
        tempPrice += addedCount * 100;
        app.totalPrice = (tempPrice / 100).toFixed(2)
      },

      getCartList() {
        const app = this
        app.isLoading = true
        CartApi.list()
          .then(result => {
            app.list = result.data.list;
            app.total = result.data.totalNum;
            app.onClearInvalidId();
          })
          .finally(() => app.isLoading = false)
      },

      onClearInvalidId() {
        const app = this
        const listIds = app.list.map(item => item.id)
        app.checkedIds = arrayIntersect(listIds, app.checkedIds)
      },

      handleToggleMode() {
        this.mode = this.mode == 'normal' ? 'edit' : 'normal'
      },

      onChangeStepper({ value }, item) {
        if (item.num == value) return
        if (!item.debounceHandle) {
          item.oldValue = item.num
          item.debounceHandle = debounce(this.onUpdateCartNum, 500)
        }
        item.num = value
        item.debounceHandle(item, item.oldValue, value)
      },

      onUpdateCartNum(item, oldValue, newValue) {
        const app = this
        CartApi.save(item.goodsId, "=", item.skuId, newValue)
          .then(result => {
            app.total = result.data.cartTotal
            app.onCalcTotalPrice()
            item.debounceHandle = null
          })
          .catch(err => {
            item.num = oldValue
            setTimeout(() => app.$toast(err.errMsg), 10)
          })
      },

      addRecommend(item) {
        item.added = !item.added;
        this.onCalcTotalPrice();
      },

      onTargetGoods(goodsId) {
        this.$navTo('pages/goods/detail', { goodsId })
      },

      onTargetIndex() {
        this.$navTo('pages/index/index')
      },

      handleCheckItem(cartId) {
        const { checkedIds } = this
        const index = checkedIds.findIndex(id => id === cartId)
        index < 0 ? checkedIds.push(cartId) : checkedIds.splice(index, 1)
      },

      handleCheckAll() {
        const { checkedIds, list } = this
        this.checkedIds = checkedIds.length === list.length ? [] : list.map(item => item.id)
      },

      handleOrder() {
        const app = this
        if (app.checkedIds.length) {
          const cartIds = app.checkedIds.join()
          app.$navTo('pages/settlement/goods', { cartIds })
        }
      },

      handleDelete() {
        const app = this
        if (!app.checkedIds.length) {
          return false
        }
        uni.showModal({
          title: '友情提示',
          content: '您确定要删除商品吗？',
          showCancel: true,
          success({ confirm }) {
            confirm && app.onClearCart()
          }
        })
      },

      onClearCart() {
        const app = this
        CartApi.clear(app.checkedIds)
          .then(result => app.getCartList())
      },

      onPullDownRefresh() {
          setTimeout(() => {
            this.getCartList();
            uni.stopPullDownRefresh();
          }, 1000)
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
  // 页面顶部
  .head-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 4rpx 30rpx;
    height: 80rpx;

    .cart-total {
      font-size: 35rpx;
      color: #2D2D2D;

      .active {
        color: #FF6B9D;
        margin: 0 2rpx;
      }
    }

    .cart-edit {
      padding-left: 20rpx;

      .icon {
        margin-right: 12rpx;
      }

      .edit {
        color: #FF6B9D;
        font-weight: bold;
      }
    }
  }

  // 分区标题
  .section-title {
    display: flex;
    align-items: center;
    padding: 20rpx 10rpx;
    margin-bottom: 8rpx;

    .section-icon {
      font-size: 28rpx;
      margin-right: 8rpx;
    }

    .section-name {
      font-size: 30rpx;
      font-weight: 600;
      color: #2D2D2D;
      margin-right: 12rpx;
    }

    .section-count {
      font-size: 24rpx;
      color: #999;
    }
  }

  // 购物车列表
  .cart-list {
    padding: 0 16rpx 180rpx 16rpx;
  }

  .cart-section {
    margin-bottom: 8rpx;
  }

  .cart-item {
    background: #fff;
    border-radius: 16rpx;
    display: flex;
    align-items: center;
    padding: 30rpx 16rpx;
    margin-bottom: 16rpx;
    box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.03);

    .item-radio {
      width: 56rpx;
      height: 80rpx;
      line-height: 80rpx;
      margin-right: 10rpx;
      text-align: center;

      .radio {
        transform: scale(0.76)
      }
    }

    .goods-image {
      width: 180rpx;
      .image {
        display: block;
        width: 100%;
        height: 160rpx;
        border-radius: 12rpx;
      }
    }

    .item-content {
      flex: 1;
      padding-left: 24rpx;

      .goods-title {
        font-size: 28rpx;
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

      .item-foot {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-top: 20rpx;

        .goods-price {
          vertical-align: bottom;
          color: #FF6B9D;

          .unit {
            font-size: 24rpx;
          }

          .value {
            font-size: 32rpx;
            color: #FF6B9D;
            font-weight: bold;
          }
        }
      }
    }
  }

  // 推荐加购区域
  .recommend-section {
    background: #fff;
    border-radius: 16rpx;
    padding: 0 16rpx 16rpx;
    box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.03);
  }

  .recommend-list {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;

    .recommend-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 16rpx 20rpx;
      border-radius: 24rpx;
      border: 2rpx solid #FFE8F0;
      background: #FFF5F8;
      min-width: 180rpx;

      .recommend-info {
        .recommend-name {
          font-size: 26rpx;
          color: #2D2D2D;
        }
        .recommend-price {
          font-size: 22rpx;
          color: #999;
          margin-top: 4rpx;
        }
      }

      .recommend-add {
        padding: 10rpx 28rpx;
        border-radius: 20rpx;
        font-size: 24rpx;
        font-weight: 500;
        background: #FF6B9D;
        color: #fff;

        &.added {
          background: #FFB8D0;
          color: #fff;
        }
      }
    }
  }

  // 空数据按钮
  .empty-ipt {
    width: 150rpx;
    margin: 0 auto;
    font-size: 28rpx;
    height: 68rpx;
    line-height: 68rpx;
    text-align: center;
    color: #fff;
    border-radius: 34rpx;
    background: linear-gradient(135deg, #FF6B9D, #FF8FB5);
    box-shadow: 0 4rpx 16rpx rgba(255,107,157,0.3);
  }

  // 底部操作栏
  .footer-fixed {
    display: flex;
    align-items: center;
    height: 180rpx;
    background: #fff;
    padding: 0rpx 0rpx 40rpx 30rpx;
    position: fixed;
    bottom: var(--window-bottom);
    left: 0;
    right: 0;
    z-index: 11;
    border-top: 2rpx solid #FFE8F0;

    .all-radio {
      width: 140rpx;
      display: flex;
      align-items: center;

      .radio {
        margin-bottom: -4rpx;
        transform: scale(0.76)
      }
    }

    .total-info {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: flex-end;
      padding-right: 30rpx;

      .goods-price {
        vertical-align: bottom;
        color: #FF6B9D;

        .unit {
          font-size: 24rpx;
        }

        .value {
          font-size: 36rpx;
          color: #FF6B9D;
          font-weight: bold;
        }
      }
    }

    .cart-action {
      width: 200rpx;

      .btn-wrapper {
        height: 100%;
        display: flex;
        align-items: center;
      }

      .btn-item {
        flex: 1;
        font-size: 28rpx;
        height: 92rpx;
        line-height: 92rpx;
        text-align: center;
        color: #fff;
      }

      .btn-main {
        background: linear-gradient(135deg, #FF6B9D, #FF8FB5);
        color: #fff;
        padding-top: 5rpx;
        border-radius: 24rpx;
        margin-right: 20rpx;
        font-weight: 600;
        box-shadow: 0 4rpx 16rpx rgba(255,107,157,0.3);
        &.disabled {
          background: #FFB8D0;
        }
      }
    }
  }
</style>
