<template>
  <div class="cart-page">
    <header class="cart-header">
      <h1 class="cart-header__title">购物车</h1>
      <span v-if="cartStore.cartCount > 0" class="cart-header__count">
        {{ cartStore.cartCount }}件商品
      </span>
    </header>

    <div v-if="!loading && cartStore.cartList.length === 0" class="cart-empty">
      <div class="cart-empty__icon">
        <van-icon name="shopping-cart-o" size="64" />
      </div>
      <p class="cart-empty__text">购物车空空如也</p>
      <button class="glass-btn cart-empty__btn" @click="router.push('/')">
        去逛逛
      </button>
    </div>

    <div v-else class="cart-list">
      <van-swipe-cell
        v-for="item in cartStore.cartList"
        :key="item.skuId"
      >
        <div class="cart-item glass-card">
          <van-checkbox
            :model-value="item.isChecked === 1"
            checked-color="var(--glass-primary)"
            @change="onToggleCheck(item.skuId, $event)"
          />
          <img
            :src="resolveImgUrl(item.imgUrl || item.skuDefaultImg)"
            class="cart-item__img"
            alt=""
          />
          <div class="cart-item__info">
            <p class="cart-item__name">{{ item.skuName }}</p>
            <div class="cart-item__bottom">
              <span class="cart-item__price">
                ¥{{ (item.cartPrice || item.skuPrice || 0).toFixed(2) }}
              </span>
              <van-stepper
                :model-value="item.skuNum"
                :min="1"
                :max="99"
                theme="round"
                @change="onNumChange(item.skuId, $event)"
              />
            </div>
          </div>
        </div>
        <template #right>
          <button class="cart-swipe-delete" @click="onDelete(item.skuId)">
            删除
          </button>
        </template>
      </van-swipe-cell>
    </div>

    <div v-if="cartStore.cartList.length > 0" class="cart-bottom">
      <div class="cart-bottom__left">
        <van-checkbox
          v-model="allChecked"
          checked-color="var(--glass-primary)"
          @change="onToggleAll"
        >
          全选
        </van-checkbox>
      </div>
      <div class="cart-bottom__right">
        <div class="cart-bottom__total">
          <span class="cart-bottom__label">合计：</span>
          <span class="cart-bottom__amount">¥{{ cartStore.checkedAmount.toFixed(2) }}</span>
        </div>
        <button
          class="glass-btn cart-bottom__checkout"
          :disabled="cartStore.checkedTotal === 0"
          @click="onCheckout"
        >
          结算{{ cartStore.checkedTotal > 0 ? `(${cartStore.checkedTotal})` : '' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog } from 'vant'
import { useCartStore } from '../store/cart'
import { resolveImgUrl } from '../utils'

const router = useRouter()
const cartStore = useCartStore()

const loading = ref(true)

const allChecked = computed({
  get: () =>
    cartStore.cartList.length > 0 &&
    cartStore.cartList.every((item) => item.isChecked === 1),
  set: () => {},
})

function onToggleCheck(skuId: number, checked: boolean) {
  cartStore.toggleCheck(skuId, checked)
}

function onToggleAll(checked: boolean) {
  cartStore.toggleAllCheck(checked)
}

function onNumChange(skuId: number, value: number) {
  const diff = value - (cartStore.cartList.find((i) => i.skuId === skuId)?.skuNum || 0)
  if (diff !== 0) {
    cartStore.addToCart(skuId, diff)
  }
}

async function onDelete(skuId: number) {
  try {
    await showConfirmDialog({ title: '提示', message: '确定要删除该商品吗？' })
    await cartStore.deleteItem(skuId)
  } catch {}
}

function onCheckout() {
  if (cartStore.checkedTotal === 0) return
  router.push('/order/confirm')
}

onMounted(async () => {
  await cartStore.fetchCartList()
  loading.value = false
})
</script>

<style scoped>
.cart-page {
  min-height: 100vh;
  padding-bottom: 70px;
  background: var(--glass-bg);
}

.cart-header {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: rgba(250, 250, 249, 0.92);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  border-bottom: 1px solid var(--glass-border-subtle);
}

.cart-header__title {
  font-family: var(--glass-font-family-heading);
  font-size: var(--glass-font-xl);
  font-weight: 700;
  color: var(--glass-text);
}

.cart-header__count {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
  background: rgba(202, 138, 4, 0.08);
  padding: 4px 12px;
  border-radius: var(--glass-radius-round);
  font-weight: 600;
}

.cart-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 120px;
  animation: fadeInUp 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.cart-empty__icon {
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(202, 138, 4, 0.08), rgba(202, 138, 4, 0.02));
  color: var(--glass-primary);
  margin-bottom: 20px;
  animation: floatSlow 3s ease-in-out infinite;
}

.cart-empty__text {
  font-size: var(--glass-font-lg);
  color: var(--glass-text-muted);
  margin-bottom: 28px;
}

.cart-empty__btn {
  min-width: 160px;
}

.cart-list {
  padding: 12px 16px;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  margin-bottom: 10px;
  animation: cardEnter 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.cart-item__img {
  width: 80px;
  height: 80px;
  border-radius: var(--glass-radius-md);
  object-fit: cover;
  flex-shrink: 0;
  background: var(--glass-bg);
}

.cart-item__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 80px;
}

.cart-item__name {
  font-size: var(--glass-font-md);
  font-weight: 600;
  color: var(--glass-text);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.cart-item__bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.cart-item__price {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-primary);
}

.cart-swipe-delete {
  height: 100%;
  width: 72px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #EF4444, #DC2626);
  color: #fff;
  font-size: var(--glass-font-md);
  font-weight: 700;
  border: none;
}

.cart-bottom {
  position: fixed;
  bottom: 56px;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.92);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  border-top: 1px solid var(--glass-border-subtle);
  box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.06);
  padding-bottom: calc(10px + env(safe-area-inset-bottom));
}

.cart-bottom__left {
  display: flex;
  align-items: center;
}

.cart-bottom__right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.cart-bottom__total {
  display: flex;
  align-items: baseline;
}

.cart-bottom__label {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-secondary);
}

.cart-bottom__amount {
  font-size: var(--glass-font-xl);
  font-weight: 700;
  color: var(--glass-primary);
  font-family: var(--glass-font-family-heading);
}

.cart-bottom__checkout {
  height: 42px;
  min-width: 100px;
  font-size: var(--glass-font-md);
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  box-shadow: var(--glass-shadow-gold);
}

.cart-bottom__checkout:disabled {
  background: linear-gradient(135deg, #78716C, #57534E);
  box-shadow: none;
}
</style>
