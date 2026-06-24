<template>
  <div class="profile-page">
    <div class="vip-card">
      <div class="vip-card__bg"></div>
      <div class="vip-card__pattern"></div>
      <div class="vip-card__content">
        <div class="vip-card__top">
          <div class="vip-card__badge">
            <van-icon name="gem-o" size="14" />
            <span>VIP会员</span>
          </div>
          <div class="vip-card__level">Lv.{{ vipLevel }}</div>
        </div>
        <div class="vip-card__user">
          <div class="vip-card__avatar">
            <img
              v-if="userInfo?.headImgUrl"
              :src="resolveImgUrl(userInfo.headImgUrl)"
              class="vip-card__avatar-img"
            />
            <van-icon v-else name="user-o" size="28" color="#FDE68A" />
            <div class="vip-card__avatar-ring"></div>
          </div>
          <div class="vip-card__info">
            <h2 class="vip-card__name">{{ userInfo?.nickName || userInfo?.username || '未登录' }}</h2>
            <p v-if="userInfo?.phone" class="vip-card__phone">{{ phoneMask(userInfo.phone) }}</p>
          </div>
        </div>
        <div class="vip-card__tools">
          <div
            v-for="item in toolList"
            :key="item.label"
            class="vip-tool"
            @click="router.push(item.path)"
          >
            <div class="vip-tool__icon">
              <van-icon :name="item.icon" size="22" />
            </div>
            <span class="vip-tool__label">{{ item.label }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="order-section glass-card">
      <div class="order-section__header">
        <h3 class="order-section__title">我的订单</h3>
        <router-link to="/order/list" class="order-section__more">
          全部 <van-icon name="arrow" size="12" />
        </router-link>
      </div>
      <div class="order-grid">
        <div
          v-for="item in orderStatusList"
          :key="item.label"
          class="order-grid__item"
          @click="router.push('/order/list')"
        >
          <div class="order-grid__icon-wrap">
            <van-icon :name="item.icon" size="22" />
            <div v-if="item.badge" class="order-grid__badge">{{ item.badge }}</div>
          </div>
          <span class="order-grid__label">{{ item.label }}</span>
        </div>
      </div>
    </div>

    <div class="menu-section glass-card">
      <div
        v-for="(item, idx) in menuList"
        :key="item.label"
        class="menu-item"
        :class="{ 'menu-item--last': idx === menuList.length - 1 }"
        @click="router.push(item.path)"
      >
        <div class="menu-item__left">
          <van-icon :name="item.icon" size="18" color="var(--glass-text-secondary)" />
          <span class="menu-item__label">{{ item.label }}</span>
        </div>
        <van-icon name="arrow" size="14" color="var(--glass-text-muted)" />
      </div>
    </div>

    <div class="logout-area">
      <button class="logout-btn" @click="onLogout">退出登录</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog } from 'vant'
import { useUserStore } from '../store/user'
import { resolveImgUrl } from '../utils'

const router = useRouter()
const userStore = useUserStore()

const userInfo = computed(() => userStore.userInfo)
const vipLevel = computed(() => 3)

const toolList = [
  { label: '优惠券', icon: 'coupon-o', path: '/coupon' },
  { label: '收藏夹', icon: 'star-o', path: '/favorite' },
  { label: '足迹', icon: 'browsing-history-o', path: '/browseHistory' },
  { label: '购物车', icon: 'shopping-cart-o', path: '/cart' },
]

const orderStatusList = [
  { label: '待付款', icon: 'clock-o', badge: '' },
  { label: '待发货', icon: 'logistics', badge: '' },
  { label: '已发货', icon: 'send-gift-o', badge: '' },
  { label: '已完成', icon: 'checked', badge: '' },
]

const menuList = [
  { label: '地址管理', icon: 'location-o', path: '/address' },
  { label: '全部订单', icon: 'orders-o', path: '/order/list' },
  { label: '帮助与反馈', icon: 'service-o', path: '/' },
  { label: '关于我们', icon: 'info-o', path: '/' },
]

function phoneMask(phone: string): string {
  if (!phone || phone.length < 7) return phone
  return phone.slice(0, 3) + '****' + phone.slice(-4)
}

async function onLogout() {
  try {
    await showConfirmDialog({ title: '提示', message: '确定要退出登录吗？' })
    await userStore.logout()
  } catch {}
}

onMounted(() => {
  if (userStore.isLoggedIn) {
    userStore.getUserInfo()
  }
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  padding-bottom: 32px;
  background: var(--glass-bg);
}

.vip-card {
  position: relative;
  margin: 16px;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.25);
  animation: cardEnter 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.vip-card__bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(145deg, #1C1917 0%, #292524 40%, #44403C 100%);
  z-index: 0;
}

.vip-card__pattern {
  position: absolute;
  inset: 0;
  z-index: 1;
  opacity: 0.06;
  background-image:
    repeating-linear-gradient(45deg, transparent, transparent 20px, rgba(255,255,255,0.1) 20px, rgba(255,255,255,0.1) 21px),
    repeating-linear-gradient(-45deg, transparent, transparent 20px, rgba(255,255,255,0.1) 20px, rgba(255,255,255,0.1) 21px);
}

.vip-card__content {
  position: relative;
  z-index: 2;
  padding: 24px 20px 20px;
}

.vip-card__top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.vip-card__badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  background: linear-gradient(135deg, #CA8A04, #A16207);
  border-radius: 20px;
  font-size: 11px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 1px;
  text-transform: uppercase;
}

.vip-card__level {
  font-size: 12px;
  font-weight: 600;
  color: #FDE68A;
  background: rgba(202, 138, 4, 0.15);
  padding: 3px 10px;
  border-radius: 12px;
}

.vip-card__user {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 24px;
}

.vip-card__avatar {
  position: relative;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: rgba(202, 138, 4, 0.12);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: visible;
}

.vip-card__avatar-img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
}

.vip-card__avatar-ring {
  position: absolute;
  inset: -3px;
  border-radius: 50%;
  border: 2px solid rgba(202, 138, 4, 0.4);
  animation: ringPulse 3s ease-in-out infinite;
}

.vip-card__info {
  flex: 1;
  min-width: 0;
}

.vip-card__name {
  font-family: var(--glass-font-family-heading);
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 3px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.vip-card__phone {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.45);
}

.vip-card__tools {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.vip-tool {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.vip-tool:active .vip-tool__icon {
  transform: scale(0.9);
}

.vip-tool__icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: rgba(202, 138, 4, 0.12);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #FDE68A;
  transition: transform 0.2s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.vip-tool__label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.65);
  font-weight: 500;
}

.order-section {
  margin: 12px 16px 0;
  padding: 18px 16px;
  border-radius: 14px;
  animation: cardEnter 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275) 0.15s both;
}

.order-section__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.order-section__title {
  font-family: var(--glass-font-family-heading);
  font-size: 16px;
  font-weight: 700;
  color: var(--glass-text);
}

.order-section__more {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 13px;
  color: var(--glass-text-muted);
  text-decoration: none;
}

.order-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 4px;
}

.order-grid__item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px 0;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s;
}

.order-grid__item:active {
  background: rgba(0, 0, 0, 0.04);
}

.order-grid__icon-wrap {
  position: relative;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(202, 138, 4, 0.1), rgba(202, 138, 4, 0.04));
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--glass-primary);
}

.order-grid__badge {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  background: #DC2626;
  color: #fff;
  font-size: 10px;
  font-weight: 700;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

.order-grid__label {
  font-size: 12px;
  color: var(--glass-text-secondary);
  font-weight: 500;
}

.menu-section {
  margin: 12px 16px 0;
  padding: 4px 16px;
  border-radius: 14px;
  animation: cardEnter 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275) 0.25s both;
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 0;
  cursor: pointer;
  border-bottom: 1px solid rgba(0, 0, 0, 0.04);
  transition: background 0.15s;
}

.menu-item--last {
  border-bottom: none;
}

.menu-item:active {
  background: rgba(0, 0, 0, 0.02);
}

.menu-item__left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.menu-item__label {
  font-size: 15px;
  color: var(--glass-text);
  font-weight: 500;
}

.logout-area {
  padding: 24px 16px 0;
  animation: cardEnter 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275) 0.3s both;
}

.logout-btn {
  width: 100%;
  height: 48px;
  border: 1px solid rgba(0, 0, 0, 0.1);
  border-radius: 14px;
  background: transparent;
  font-size: 15px;
  font-weight: 500;
  color: var(--glass-text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}

.logout-btn:active {
  background: rgba(0, 0, 0, 0.03);
  border-color: rgba(0, 0, 0, 0.15);
}

@keyframes cardEnter {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.97);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@keyframes ringPulse {
  0%, 100% { opacity: 0.4; transform: scale(1); }
  50% { opacity: 0.8; transform: scale(1.06); }
}
</style>
