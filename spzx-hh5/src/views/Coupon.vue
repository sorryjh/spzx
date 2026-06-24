<template>
  <div class="coupon-page">
    <header class="page-header">
      <div class="page-header__back" @click="router.back()">
        <van-icon name="arrow-left" size="20" />
      </div>
      <h1 class="page-header__title">我的优惠券</h1>
      <div class="page-header__right"></div>
    </header>

    <div v-if="loading" class="loading-state">
      <van-loading type="spinner" color="var(--glass-primary)" size="40" />
    </div>

    <div v-else-if="list.length === 0" class="empty-state">
      <van-icon name="coupon-o" size="64" color="var(--glass-text-muted)" />
      <p class="empty-state__text">暂无优惠券</p>
    </div>

    <div v-else class="coupon-list">
      <div
        v-for="item in list"
        :key="item.id"
        class="coupon-card glass-card"
      >
        <div class="coupon-card__left">
          <div v-if="item.couponType === 1" class="coupon-card__amount">
            <span class="coupon-card__symbol">¥</span>
            <span class="coupon-card__value">{{ item.amount }}</span>
          </div>
          <div v-else class="coupon-card__amount">
            <span class="coupon-card__value">{{ item.discount }}</span>
            <span class="coupon-card__symbol">折</span>
          </div>
          <p class="coupon-card__condition">
            {{ item.minAmount > 0 ? `满${item.minAmount}可用` : '无门槛' }}
          </p>
        </div>
        <div class="coupon-card__divider"></div>
        <div class="coupon-card__right">
          <h3 class="coupon-card__name">{{ item.couponName }}</h3>
          <p class="coupon-card__time">
            {{ formatDate(item.startTime) }} - {{ formatDate(item.endTime) }}
          </p>
          <button class="coupon-card__btn" @click="goUse">去使用</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyCoupons } from '../api/coupon'

const router = useRouter()
const loading = ref(true)
const list = ref<any[]>([])

function formatDate(dateStr: string): string {
  if (!dateStr) return ''
  return dateStr.slice(0, 10)
}

async function loadList() {
  loading.value = true
  try {
    const res = await getMyCoupons()
    list.value = Array.isArray(res) ? res : []
  } catch {
    list.value = []
  } finally {
    loading.value = false
  }
}

function goUse() {
  router.push('/')
}

onMounted(loadList)
</script>

<style scoped>
.coupon-page {
  min-height: 100vh;
  background: var(--glass-bg);
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 50px;
  padding: 0 16px;
  background: var(--glass-bg-card);
  backdrop-filter: blur(var(--glass-blur));
  -webkit-backdrop-filter: blur(var(--glass-blur));
  border-bottom: 1px solid var(--glass-border);
  position: sticky;
  top: 0;
  z-index: 10;
}

.page-header__back {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--glass-text);
}

.page-header__title {
  font-family: var(--glass-font-family-heading);
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
}

.page-header__right {
  width: 40px;
}

.loading-state {
  display: flex;
  justify-content: center;
  padding-top: 120px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding-top: 120px;
}

.empty-state__text {
  font-size: var(--glass-font-md);
  color: var(--glass-text-muted);
}

.coupon-list {
  padding: 12px 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.coupon-card {
  display: flex;
  align-items: stretch;
  border-radius: var(--glass-radius-lg);
  overflow: hidden;
  min-height: 100px;
}

.coupon-card__left {
  flex-shrink: 0;
  width: 100px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  background: linear-gradient(135deg, #FEF3C7, #FDE68A);
  padding: 12px;
}

.coupon-card__amount {
  display: flex;
  align-items: baseline;
  color: #B45309;
}

.coupon-card__symbol {
  font-size: var(--glass-font-sm);
  font-weight: 700;
}

.coupon-card__value {
  font-size: 28px;
  font-weight: 700;
  font-family: var(--glass-font-family-heading);
  line-height: 1;
}

.coupon-card__condition {
  font-size: var(--glass-font-xs);
  color: #92400E;
}

.coupon-card__divider {
  width: 1px;
  background: repeating-linear-gradient(
    to bottom,
    transparent,
    transparent 4px,
    rgba(202, 138, 4, 0.2) 4px,
    rgba(202, 138, 4, 0.2) 8px
  );
}

.coupon-card__right {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 6px;
  padding: 12px 16px;
}

.coupon-card__name {
  font-size: var(--glass-font-md);
  font-weight: 700;
  color: var(--glass-text);
}

.coupon-card__time {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
}

.coupon-card__btn {
  align-self: flex-start;
  height: 28px;
  padding: 0 16px;
  border: none;
  border-radius: var(--glass-radius-round);
  background: linear-gradient(135deg, #CA8A04, #A16207);
  color: #fff;
  font-size: var(--glass-font-xs);
  font-weight: 600;
  cursor: pointer;
  transition: all var(--glass-transition-fast);
}

.coupon-card__btn:active {
  transform: scale(0.96);
}
</style>
