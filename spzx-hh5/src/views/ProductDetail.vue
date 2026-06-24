<template>
  <div class="detail-page">
    <div v-if="pageLoading" class="loading-state">
      <van-loading type="spinner" color="var(--glass-primary)" size="40" />
      <p>加载中...</p>
    </div>

    <template v-else>
      <div class="hero-section">
        <van-swipe :autoplay="4000" indicator-color="var(--glass-primary)" class="hero-swipe">
          <van-swipe-item v-for="(img, idx) in allImages" :key="idx">
            <img :src="resolveImgUrl(img)" class="hero-image" />
          </van-swipe-item>
        </van-swipe>
        <div class="back-btn" @click="router.back()">
          <van-icon name="arrow-left" size="20" />
        </div>
      </div>

      <div class="price-card">
        <div class="price-card__inner">
          <div class="price-card__main">
            <div class="price-card__price-row">
              <span class="price-card__symbol">¥</span>
              <span class="price-card__value">{{ detail.productSku?.salePrice || '0.00' }}</span>
            </div>
            <span v-if="detail.productSku?.marketPrice" class="price-card__original">
              ¥{{ detail.productSku.marketPrice }}
            </span>
          </div>
          <div class="price-card__sold">
            <span class="price-card__sold-text">已售 {{ formatSales(detail.productSku?.saleNum) }} 件</span>
          </div>
        </div>
      </div>

      <div class="product-info-card">
        <h1 class="product-title">{{ detail.product?.name || detail.productSku?.skuName }}</h1>
        <div class="product-meta">
          <span class="product-meta__item product-meta__item--stock">
            <van-icon name="warning-o" size="12" />
            库存仅剩 {{ detail.productSku?.stockNum ?? 0 }} 件
          </span>
          <span class="product-meta__item product-meta__item--views">
            <van-icon name="eye-o" size="12" />
            {{ viewCount }} 人看过
          </span>
        </div>
      </div>

      <div class="detail-section" v-if="detail.detailsImageUrlList?.length">
        <div class="section-header">
          <div class="section-header__line"></div>
          <span class="section-header__text">商品详情</span>
          <div class="section-header__line"></div>
        </div>
        <div class="detail-images">
          <img
            v-for="(img, idx) in detail.detailsImageUrlList"
            :key="idx"
            :src="resolveImgUrl(img)"
            class="detail-img"
            loading="lazy"
          />
        </div>
      </div>

      <div class="bottom-spacer"></div>

      <div class="action-bar">
        <div class="action-bar__inner">
          <div class="action-bar__icons">
            <div class="action-icon-btn" @click="toggleFavorite">
              <van-icon :name="isFavorite ? 'star' : 'star-o'" size="22" :color="isFavorite ? '#CA8A04' : ''" />
              <span class="action-icon-label">{{ isFavorite ? '已收藏' : '收藏' }}</span>
            </div>
            <div class="action-icon-btn" @click="goCart">
              <van-icon name="shopping-cart-o" size="22" />
              <span v-if="cartStore.cartCount > 0" class="action-badge">
                {{ cartStore.cartCount > 99 ? '99+' : cartStore.cartCount }}
              </span>
              <span class="action-icon-label">购物车</span>
            </div>
          </div>
          <div class="action-bar__buttons">
            <button class="btn-add-cart" @click="handleAddCart">加入购物车</button>
            <button class="btn-buy-now" @click="handleBuyNow">
              <span v-if="isOutOfStock" class="btn-buy-now__disabled">已售罄</span>
              <span v-else>立即购买</span>
            </button>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { getProductDetail } from '../api/product'
import { buyNow } from '../api/order'
import { addCollect, cancelCollect, isCollected } from '../api/favorite'
import { addBrowseHistory } from '../api/browseHistory'
import { useCartStore } from '../store/cart'
import { useTradeStore } from '../store/trade'
import { resolveImgUrl } from '../utils'

const router = useRouter()
const route = useRoute()
const cartStore = useCartStore()
const tradeStore = useTradeStore()

const detail = ref<Record<string, any>>({})
const pageLoading = ref(true)
const isFavorite = ref(false)

const allImages = computed(() => {
  if (!detail.value) return []
  const imgs: string[] = []
  if (detail.value.sliderUrlList?.length) {
    imgs.push(...detail.value.sliderUrlList)
  }
  if (detail.value.productSku?.thumbImg && !imgs.includes(detail.value.productSku.thumbImg)) {
    imgs.push(detail.value.productSku.thumbImg)
  }
  return imgs.length ? imgs : ['']
})

const isLowStock = computed(() => {
  const stock = detail.value.productSku?.stockNum
  return stock !== undefined && stock > 0 && stock <= 10
})

const isOutOfStock = computed(() => {
  const stock = detail.value.productSku?.stockNum
  return stock !== undefined && stock <= 0
})

const viewCount = computed(() => {
  const saleNum = detail.value.productSku?.saleNum || 0
  const base = saleNum > 0 ? saleNum * 3 : Math.floor(Math.random() * 500) + 100
  return base
})

function formatSales(num: number | undefined): string {
  if (num === undefined || num === null || num === 0) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  }
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return String(num)
}

async function fetchDetail() {
  const skuId = route.params.skuId as string
  if (!skuId) return
  pageLoading.value = true
  try {
    const res = await getProductDetail(skuId)
    detail.value = res || {}
    try { await addBrowseHistory(Number(skuId)) } catch {}
    try { isFavorite.value = await isCollected(Number(skuId)) } catch {}
  } catch {
    showToast('商品信息加载失败')
  } finally {
    pageLoading.value = false
  }
}

async function toggleFavorite() {
  const skuId = detail.value.productSku?.skuId || route.params.skuId
  if (!skuId) return
  try {
    if (isFavorite.value) {
      await cancelCollect(Number(skuId))
      isFavorite.value = false
      showToast({ message: '已取消收藏', type: 'success' })
    } else {
      await addCollect(Number(skuId))
      isFavorite.value = true
      showToast({ message: '已收藏', type: 'success' })
    }
  } catch {
    showToast('操作失败，请重试')
  }
}

async function handleAddCart() {
  const skuId = detail.value.productSku?.skuId || route.params.skuId
  if (!skuId) return
  try {
    await cartStore.addToCart(Number(skuId), 1)
    showToast({ message: '已加入购物车', type: 'success' })
  } catch {
    showToast('添加失败，请重试')
  }
}

async function handleBuyNow() {
  if (isOutOfStock.value) {
    showToast('该商品已售罄')
    return
  }
  const skuId = detail.value.productSku?.skuId || route.params.skuId
  if (!skuId) return
  try {
    let res
    try {
      res = await buyNow(Number(skuId))
    } catch {
      const sku = detail.value.productSku
      res = {
        totalAmount: sku?.salePrice || 0,
        orderItemList: [{
          skuId: sku?.skuId || Number(skuId),
          skuName: sku?.skuName || detail.value.product?.name || '',
          thumbImg: sku?.thumbImg || '',
          skuPrice: sku?.salePrice || 0,
          skuNum: 1,
        }],
      }
    }
    tradeStore.setBuyNowTrade(res)
    router.push('/order/confirm')
  } catch {
    showToast('操作失败，请重试')
  }
}

function goCart() {
  router.push('/cart')
}

onMounted(fetchDetail)
</script>

<style scoped>
.detail-page {
  min-height: 100vh;
  background: var(--glass-bg);
  padding-bottom: calc(60px + env(safe-area-inset-bottom));
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 80vh;
  gap: var(--glass-spacing-lg);
  color: var(--glass-text-muted);
  font-size: var(--glass-font-md);
}

.hero-section {
  position: relative;
  width: 100%;
}

.hero-swipe {
  width: 100%;
  height: 375px;
}

.hero-image {
  width: 100%;
  height: 375px;
  object-fit: cover;
}

.back-btn {
  position: absolute;
  top: calc(env(safe-area-inset-top, 0px) + 12px);
  left: 12px;
  z-index: 10;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(28, 25, 23, 0.45);
  -webkit-backdrop-filter: blur(12px);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 50%;
  color: var(--glass-text-white);
  cursor: pointer;
  transition: all var(--glass-transition-fast);
}

.back-btn:active {
  transform: scale(0.9);
  background: rgba(28, 25, 23, 0.65);
}

.price-card {
  margin: -24px var(--glass-spacing-md) 0;
  position: relative;
  z-index: 2;
}

.price-card__inner {
  background: rgba(28, 25, 23, 0.82);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.4);
  backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.4);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: var(--glass-radius-lg);
  padding: var(--glass-spacing-lg) var(--glass-spacing-xl);
  box-shadow: var(--glass-shadow-lg), inset 0 1px 0 rgba(255, 255, 255, 0.06);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.price-card__main {
  display: flex;
  align-items: baseline;
  gap: var(--glass-spacing-sm);
}

.price-card__price-row {
  display: flex;
  align-items: baseline;
}

.price-card__symbol {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-primary);
  margin-right: 2px;
}

.price-card__value {
  font-size: 32px;
  font-weight: 700;
  color: var(--glass-primary);
  font-family: var(--glass-font-family-heading);
  letter-spacing: -0.5px;
}

.price-card__original {
  font-size: var(--glass-font-sm);
  color: rgba(255, 255, 255, 0.4);
  text-decoration: line-through;
}

.price-card__sold {
  display: flex;
  align-items: center;
}

.price-card__sold-text {
  font-size: var(--glass-font-sm);
  color: rgba(255, 255, 255, 0.6);
  white-space: nowrap;
}

.product-info-card {
  margin: var(--glass-spacing-md);
  background: var(--glass-bg-card);
  -webkit-backdrop-filter: blur(var(--glass-blur)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur)) saturate(1.6);
  border: 1px solid var(--glass-border);
  border-radius: var(--glass-radius-md);
  box-shadow: var(--glass-shadow-sm), inset 0 1px 0 rgba(255, 255, 255, 0.9);
  padding: var(--glass-spacing-lg);
}

.product-title {
  font-size: var(--glass-font-xl);
  font-weight: 700;
  font-family: var(--glass-font-family-heading);
  color: var(--glass-text);
  line-height: 1.4;
  margin-bottom: var(--glass-spacing-sm);
}

.product-meta {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-md);
  flex-wrap: wrap;
}

.product-meta__item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: var(--glass-font-sm);
  color: var(--glass-text-secondary);
}

.product-meta__item--stock {
  color: #F59E0B;
  font-weight: 600;
}

.product-meta__item--views {
  color: var(--glass-text-muted);
}

.detail-section {
  margin: var(--glass-spacing-lg) var(--glass-spacing-md) 0;
}

.section-header {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-md);
  margin-bottom: var(--glass-spacing-lg);
}

.section-header__line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(202, 138, 4, 0.3), transparent);
}

.section-header__text {
  font-size: var(--glass-font-md);
  font-weight: 700;
  color: var(--glass-text);
  white-space: nowrap;
}

.detail-images {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.detail-img {
  width: 100%;
  display: block;
}

.bottom-spacer {
  height: 20px;
}

.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.92);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  border-top: 1px solid var(--glass-border);
  box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.06);
  padding-bottom: env(safe-area-inset-bottom);
}

.action-bar__inner {
  display: flex;
  align-items: center;
  height: 56px;
  padding: 0 var(--glass-spacing-md);
  gap: var(--glass-spacing-md);
}

.action-bar__icons {
  flex-shrink: 0;
  display: flex;
  gap: 16px;
}

.action-icon-btn {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  color: var(--glass-text-secondary);
  cursor: pointer;
  transition: color var(--glass-transition-fast);
}

.action-icon-btn:active {
  color: var(--glass-primary);
}

.action-badge {
  position: absolute;
  top: -6px;
  right: -10px;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  font-size: 9px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #EF4444, #DC2626);
  border-radius: 8px;
  line-height: 16px;
  text-align: center;
  box-shadow: 0 2px 6px rgba(239, 68, 68, 0.3);
}

.action-icon-label {
  font-size: 10px;
  font-weight: 500;
}

.action-bar__buttons {
  flex: 1;
  display: flex;
  gap: var(--glass-spacing-sm);
  height: 42px;
}

.btn-add-cart {
  flex: 1;
  border: none;
  border-radius: var(--glass-radius-round);
  background: linear-gradient(135deg, var(--glass-secondary), #57534E);
  color: var(--glass-text-white);
  font-size: var(--glass-font-md);
  font-weight: 700;
  cursor: pointer;
  box-shadow: var(--glass-shadow-md);
  transition: all var(--glass-transition-spring);
  position: relative;
  overflow: hidden;
}

.btn-add-cart:active {
  transform: scale(0.96);
  box-shadow: var(--glass-shadow-sm);
}

.btn-buy-now {
  flex: 1;
  border: none;
  border-radius: var(--glass-radius-round);
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  color: #fff;
  font-size: var(--glass-font-md);
  font-weight: 700;
  cursor: pointer;
  box-shadow: var(--glass-shadow-gold);
  transition: all var(--glass-transition-spring);
  position: relative;
  overflow: hidden;
}

.btn-buy-now::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  animation: shimmerSlide 3s ease-in-out infinite;
}

.btn-buy-now:active {
  transform: scale(0.96);
  box-shadow: 0 2px 8px rgba(202, 138, 4, 0.2);
}

.btn-buy-now__disabled {
  opacity: 0.6;
}

@keyframes shimmerSlide {
  0%, 100% { left: -100%; }
  50% { left: 100%; }
}
</style>
