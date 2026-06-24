<template>
  <div class="home-page">
    <section class="hero">
      <div class="hero__bg">
        <div class="hero__gradient"></div>
        <div class="hero__orb hero__orb--1"></div>
        <div class="hero__orb hero__orb--2"></div>
        <div class="hero__orb hero__orb--3"></div>
      </div>

      <div class="hero__content">
        <div class="hero__header">
          <div class="hero__brand">
            <div class="hero__logo">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
                <path d="M12 2L2 7L12 12L22 7L12 2Z" fill="url(#logoGrad1)"/>
                <path d="M2 17L12 22L22 17" stroke="url(#logoGrad2)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M2 12L12 17L22 12" stroke="url(#logoGrad2)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <defs>
                  <linearGradient id="logoGrad1" x1="2" y1="2" x2="22" y2="12" gradientUnits="userSpaceOnUse">
                    <stop stop-color="#FDE68A"/>
                    <stop offset="1" stop-color="#CA8A04"/>
                  </linearGradient>
                  <linearGradient id="logoGrad2" x1="2" y1="12" x2="22" y2="22" gradientUnits="userSpaceOnUse">
                    <stop stop-color="#FDE68A"/>
                    <stop offset="1" stop-color="#CA8A04"/>
                  </linearGradient>
                </defs>
              </svg>
            </div>
            <h1 class="hero__title">尚品优选</h1>
          </div>
          <p class="hero__subtitle">精选好物 · 品质生活</p>
        </div>

        <div class="hero__search" @click="goSearch">
          <svg class="hero__search-icon" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#A8A29E" stroke-width="2">
            <circle cx="11" cy="11" r="8"/>
            <path d="M21 21L16.65 16.65"/>
          </svg>
          <span class="hero__search-text">搜索商品、品牌</span>
          <div class="hero__search-btn">搜索</div>
        </div>
      </div>

      <div class="hero__swipe-wrap" v-if="banners.length">
        <van-swipe :autoplay="4000" lazy-render indicator-color="#CA8A04" class="hero__swipe">
          <van-swipe-item v-for="banner in banners" :key="banner.id">
            <div class="hero__banner" @click="onBannerClick(banner)">
              <img :src="resolveImgUrl(banner.imgUrl)" :alt="banner.title" class="hero__banner-img" />
            </div>
          </van-swipe-item>
        </van-swipe>
      </div>
    </section>

    <section class="section quick-nav" v-if="categoryList.length">
      <div class="quick-nav__grid">
        <router-link
          v-for="(item, idx) in categoryList"
          :key="item.id"
          :to="`/product/list?category1Id=${item.id}`"
          class="quick-nav__item"
          :style="{ animationDelay: `${idx * 40}ms` }"
        >
          <div class="quick-nav__icon-wrap">
            <img
              v-if="item.imageUrl"
              :src="resolveImgUrl(item.imageUrl)"
              :alt="item.name"
              class="quick-nav__icon"
            />
            <span v-else class="quick-nav__icon-text">{{ item.name.charAt(0) }}</span>
          </div>
          <span class="quick-nav__name">{{ item.name }}</span>
        </router-link>
      </div>
    </section>

    <section class="section brands-section" v-if="brandList.length">
      <div class="section__header">
        <div class="section__title-wrap">
          <div class="section__title-icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z" fill="#CA8A04"/>
            </svg>
          </div>
          <h2 class="section__title">品牌精选</h2>
        </div>
        <span class="section__more" @click="goBrandList">
          查看更多
          <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 18L15 12L9 6"/>
          </svg>
        </span>
      </div>
      <div class="brand-scroll">
        <div class="brand-scroll__track">
          <router-link
            v-for="brand in brandList"
            :key="brand.id"
            :to="`/product/list?brandId=${brand.id}`"
            class="brand-card"
          >
            <div class="brand-card__logo-wrap">
              <img
                :src="resolveImgUrl(brand.logo)"
                :alt="brand.name"
                class="brand-card__logo"
              />
            </div>
            <span class="brand-card__name">{{ brand.name }}</span>
          </router-link>
        </div>
      </div>
    </section>

    <section class="section hot-section" v-if="hotProductList.length">
      <div class="section__header">
        <div class="section__title-wrap">
          <div class="section__title-icon section__title-icon--fire">
            <van-icon name="fire-o" size="16" color="#EF4444" />
          </div>
          <h2 class="section__title">热销好物</h2>
        </div>
        <span class="section__more" @click="goProductList">
          查看更多
          <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 18L15 12L9 6"/>
          </svg>
        </span>
      </div>
      <div class="product-grid">
        <router-link
          v-for="(product, idx) in hotProductList"
          :key="product.id"
          :to="`/product/${product.id}`"
          class="product-card"
          :style="{ animationDelay: `${idx * 60}ms` }"
        >
          <div class="product-card__image-wrap">
            <img
              :src="resolveImgUrl(product.thumbImg)"
              :alt="product.skuName"
              class="product-card__image"
              loading="lazy"
            />
            <div class="product-card__tag" v-if="product.saleNum > 100">热卖</div>
          </div>
          <div class="product-card__info">
            <h3 class="product-card__name">{{ product.skuName }}</h3>
            <div class="product-card__bottom">
              <div class="product-card__price-wrap">
                <span class="product-card__price">
                  <em>¥</em>{{ product.salePrice }}
                </span>
                <span v-if="product.marketPrice && product.marketPrice > product.salePrice" class="product-card__original">
                  ¥{{ product.marketPrice }}
                </span>
              </div>
              <span class="product-card__sales" v-if="product.saleNum">
                已售 {{ formatSales(product.saleNum) }}
              </span>
            </div>
          </div>
        </router-link>
      </div>
    </section>

    <div class="loading-wrap" v-if="loading">
      <div class="loading-spinner">
        <div class="loading-spinner__dot"></div>
        <div class="loading-spinner__dot"></div>
        <div class="loading-spinner__dot"></div>
      </div>
      <span class="loading-text">加载中...</span>
    </div>

    <div class="empty-wrap" v-if="!loading && !hotProductList.length && !categoryList.length">
      <div class="empty-state">
        <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="#A8A29E" stroke-width="1.5">
          <path d="M21 21L16.65 16.65M19 11C19 15.4183 15.4183 19 11 19C6.58172 19 3 15.4183 3 11C3 6.58172 6.58172 3 11 3C15.4183 3 19 6.58172 19 11Z"/>
        </svg>
        <p class="empty-state__text">暂无数据</p>
        <p class="empty-state__sub">下拉刷新试试</p>
      </div>
    </div>

    <CouponGiftPopup v-model:visible="showGiftPopup" @claimed="onCouponClaimed" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getIndexData } from '@/api/product'
import { resolveImgUrl } from '@/utils'
import { checkCouponClaimed } from '@/api/coupon'
import { useUserStore } from '@/store/user'
import CouponGiftPopup from '@/components/CouponGiftPopup.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const banners = ref<any[]>([])
const categoryList = ref<any[]>([])
const hotProductList = ref<any[]>([])
const brandList = ref<any[]>([])
const showGiftPopup = ref(false)

function formatSales(num: number): string {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  }
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return String(num)
}

async function loadData() {
  loading.value = true
  try {
    const res = await getIndexData()
    const data = res || {}
    banners.value = data.bannerList || []
    categoryList.value = (data.categoryList || []).slice(0, 10)
    hotProductList.value = (data.productSkuList || []).slice(0, 10)
    brandList.value = (data.brandList || []).slice(0, 12)
  } catch (e) {
    console.error('Failed to load index data:', e)
  } finally {
    loading.value = false
  }
}

async function checkNewUserGift() {
  if (!userStore.isLoggedIn) return
  const giftClaimed = localStorage.getItem('coupon_gift_claimed')
  if (giftClaimed === 'true') return
  try {
    const claimed = await checkCouponClaimed()
    if (!claimed) {
      showGiftPopup.value = true
    } else {
      localStorage.setItem('coupon_gift_claimed', 'true')
    }
  } catch {
    // ignore
  }
}

function onCouponClaimed() {
  localStorage.setItem('coupon_gift_claimed', 'true')
}

function goSearch() {
  router.push('/product/list')
}

function goProductList() {
  router.push('/product/list')
}

function goBrandList() {
  router.push('/product/list')
}

function onBannerClick(banner: any) {
  if (banner.productId || banner.skuId) {
    router.push(`/product/${banner.productId || banner.skuId}`)
  } else if (banner.url) {
    router.push(banner.url)
  }
}

onMounted(() => {
  loadData()
  checkNewUserGift()
})
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  padding-bottom: calc(70px + env(safe-area-inset-bottom));
  background: var(--glass-bg);
}

.hero {
  position: relative;
  background: linear-gradient(160deg, #1C1917 0%, #292524 50%, #1C1917 100%);
  padding: 40px 16px 24px;
  overflow: hidden;
}

.hero__bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.hero__gradient {
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at top right, rgba(202, 138, 4, 0.15), transparent 60%);
}

.hero__orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.3;
  pointer-events: none;
  animation: glassPulse 6s ease-in-out infinite;
}

.hero__orb--1 {
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, #CA8A04, transparent 70%);
  top: -60px;
  right: -40px;
  animation-delay: 0s;
}

.hero__orb--2 {
  width: 150px;
  height: 150px;
  background: radial-gradient(circle, #EAB308, transparent 70%);
  bottom: 0;
  left: -30px;
  animation-delay: 2s;
}

.hero__orb--3 {
  width: 100px;
  height: 100px;
  background: radial-gradient(circle, #FDE68A, transparent 70%);
  top: 40%;
  left: 60%;
  animation-delay: 4s;
  opacity: 0.15;
}

.hero__content {
  position: relative;
  z-index: 2;
}

.hero__header {
  margin-bottom: 20px;
}

.hero__brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.hero__logo {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: floatSlow 3s ease-in-out infinite;
}

.hero__title {
  font-family: var(--glass-font-family-heading);
  font-size: 28px;
  font-weight: 700;
  color: #FFFFFF;
  letter-spacing: 3px;
  background: linear-gradient(135deg, #FFFFFF 0%, #FDE68A 50%, #CA8A04 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.hero__subtitle {
  color: rgba(255, 255, 255, 0.5);
  font-size: var(--glass-font-sm);
  letter-spacing: 4px;
  margin-left: 42px;
}

.hero__search {
  display: flex;
  align-items: center;
  height: 48px;
  padding: 0 4px 0 16px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: var(--glass-radius-round);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  transition: all var(--glass-transition-normal);
  cursor: pointer;
}

.hero__search:active {
  background: rgba(255, 255, 255, 0.12);
  border-color: rgba(202, 138, 4, 0.3);
}

.hero__search-icon {
  flex-shrink: 0;
  margin-right: 10px;
}

.hero__search-text {
  flex: 1;
  color: rgba(255, 255, 255, 0.4);
  font-size: var(--glass-font-md);
}

.hero__search-btn {
  height: 40px;
  padding: 0 20px;
  background: linear-gradient(135deg, #CA8A04, #A16207);
  border-radius: var(--glass-radius-round);
  color: #fff;
  font-size: var(--glass-font-md);
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--glass-transition-fast);
}

.hero__search-btn:active {
  transform: scale(0.96);
}

.hero__swipe-wrap {
  position: relative;
  z-index: 2;
  margin-top: 20px;
}

.hero__swipe {
  border-radius: var(--glass-radius-lg);
  overflow: hidden;
}

.hero__banner {
  position: relative;
  overflow: hidden;
}

.hero__banner-img {
  width: 100%;
  height: 160px;
  object-fit: cover;
  display: block;
}

.section {
  padding: 0 16px;
  margin-top: 24px;
}

.section__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.section__title-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}

.section__title-icon {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(202, 138, 4, 0.1);
  border-radius: 8px;
}

.section__title-icon--fire {
  background: rgba(239, 68, 68, 0.1);
}

.section__title {
  font-family: var(--glass-font-family-heading);
  font-size: var(--glass-font-xl);
  font-weight: 700;
  color: var(--glass-text);
}

.section__more {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
  cursor: pointer;
  transition: color var(--glass-transition-fast);
}

.section__more:active {
  color: var(--glass-primary);
}

.quick-nav {
  margin-top: -12px;
  position: relative;
  z-index: 3;
}

.quick-nav__grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px 8px;
  background: var(--glass-bg-card);
  backdrop-filter: blur(var(--glass-blur));
  -webkit-backdrop-filter: blur(var(--glass-blur));
  border: 1px solid var(--glass-border);
  border-radius: var(--glass-radius-lg);
  box-shadow: var(--glass-shadow-lg), inset 0 1px 0 rgba(255, 255, 255, 0.9);
  padding: 20px 12px;
}

.quick-nav__item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: inherit;
  animation: staggerIn 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
  transition: transform var(--glass-transition-fast);
}

.quick-nav__item:active {
  transform: scale(0.92);
}

.quick-nav__icon-wrap {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(202, 138, 4, 0.08), rgba(202, 138, 4, 0.02));
  border: 1px solid rgba(202, 138, 4, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  transition: all var(--glass-transition-normal);
}

.quick-nav__item:active .quick-nav__icon-wrap {
  background: linear-gradient(135deg, rgba(202, 138, 4, 0.15), rgba(202, 138, 4, 0.05));
  border-color: rgba(202, 138, 4, 0.2);
  box-shadow: 0 4px 12px rgba(202, 138, 4, 0.15);
}

.quick-nav__icon {
  width: 32px;
  height: 32px;
  object-fit: contain;
}

.quick-nav__icon-text {
  font-size: 20px;
  font-weight: 700;
  color: var(--glass-primary);
}

.quick-nav__name {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-secondary);
  font-weight: 600;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 64px;
}

.brand-scroll {
  margin: 0 -16px;
  padding: 0 16px;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  scrollbar-width: none;
}

.brand-scroll::-webkit-scrollbar {
  display: none;
}

.brand-scroll__track {
  display: flex;
  gap: 12px;
  padding: 4px 0 12px;
}

.brand-card {
  flex-shrink: 0;
  width: 88px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 16px 12px;
  background: var(--glass-bg-card);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid var(--glass-border);
  border-radius: var(--glass-radius-md);
  box-shadow: var(--glass-shadow-sm), inset 0 1px 0 rgba(255, 255, 255, 0.8);
  text-decoration: none;
  color: inherit;
  transition: all var(--glass-transition-normal);
}

.brand-card:active {
  transform: scale(0.95);
  box-shadow: var(--glass-shadow-gold);
  border-color: rgba(202, 138, 4, 0.25);
}

.brand-card__logo-wrap {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.brand-card__logo {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.brand-card__name {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-secondary);
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 72px;
  text-align: center;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.product-card {
  display: flex;
  flex-direction: column;
  background: var(--glass-bg-card);
  backdrop-filter: blur(var(--glass-blur));
  -webkit-backdrop-filter: blur(var(--glass-blur));
  border: 1px solid var(--glass-border);
  border-radius: var(--glass-radius-lg);
  box-shadow: var(--glass-shadow-md), inset 0 1px 0 rgba(255, 255, 255, 0.9);
  overflow: hidden;
  text-decoration: none;
  color: inherit;
  animation: cardEnter 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
  transition: all var(--glass-transition-normal);
}

.product-card:active {
  transform: scale(0.97);
  box-shadow: var(--glass-shadow-lg), 0 4px 20px rgba(202, 138, 4, 0.15);
}

.product-card__image-wrap {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  background: linear-gradient(135deg, #F5F5F4, #E7E5E4);
  overflow: hidden;
}

.product-card__image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.product-card:active .product-card__image {
  transform: scale(1.04);
}

.product-card__tag {
  position: absolute;
  top: 8px;
  left: 8px;
  display: inline-flex;
  align-items: center;
  height: 22px;
  padding: 0 10px;
  background: linear-gradient(135deg, #EF4444, #DC2626);
  color: #fff;
  font-size: 10px;
  font-weight: 700;
  border-radius: var(--glass-radius-round);
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.3);
}

.product-card__info {
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.product-card__name {
  font-size: var(--glass-font-sm);
  font-weight: 600;
  color: var(--glass-text);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  min-height: 2.8em;
}

.product-card__bottom {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.product-card__price-wrap {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.product-card__price {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: #CA8A04;
  font-family: var(--glass-font-family-heading);
}

.product-card__price em {
  font-style: normal;
  font-size: var(--glass-font-xs);
}

.product-card__original {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
  text-decoration: line-through;
}

.product-card__sales {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
}

.loading-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 60px 0;
}

.loading-spinner {
  display: flex;
  gap: 6px;
}

.loading-spinner__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--glass-primary);
  animation: loadingBounce 1.4s ease-in-out infinite both;
}

.loading-spinner__dot:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-spinner__dot:nth-child(2) {
  animation-delay: -0.16s;
}

.loading-text {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
}

@keyframes loadingBounce {
  0%, 80%, 100% {
    transform: scale(0);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.empty-wrap {
  padding: 40px 0 80px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.empty-state__text {
  font-size: var(--glass-font-lg);
  font-weight: 600;
  color: var(--glass-text-secondary);
}

.empty-state__sub {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
}

@keyframes floatSlow {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-4px); }
}

@keyframes staggerIn {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes cardEnter {
  from {
    opacity: 0;
    transform: translateY(16px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@keyframes glassPulse {
  0%, 100% { transform: scale(1); opacity: 0.3; }
  50% { transform: scale(1.1); opacity: 0.4; }
}
</style>
