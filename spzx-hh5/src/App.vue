<template>
  <router-view v-slot="{ Component }">
    <transition :name="transitionName" mode="out-in">
      <keep-alive :include="cachedViews">
        <component :is="Component" />
      </keep-alive>
    </transition>
  </router-view>

  <nav v-if="showTabBar" class="tab-bar">
    <div class="tab-bar__inner">
      <router-link
        v-for="tab in tabs"
        :key="tab.path"
        :to="tab.path"
        class="tab-item"
        :class="{ 'tab-item--active': isActive(tab.path) }"
      >
        <div class="tab-icon-wrap">
          <van-icon :name="tab.icon" size="22" />
          <span v-if="tab.path === '/cart' && cartCount > 0" class="tab-badge">
            {{ cartCount > 99 ? '99+' : cartCount }}
          </span>
        </div>
        <span class="tab-label">{{ tab.label }}</span>
      </router-link>
    </div>
  </nav>

  <FloatingAiButton />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useCartStore } from './store/cart'
import FloatingAiButton from './components/FloatingAiButton.vue'

const route = useRoute()
const cartStore = useCartStore()

const TAB_ROUTES = ['/', '/category', '/cart', '/profile']
const cachedViews = ['Home', 'Category']

const showTabBar = computed(() => TAB_ROUTES.includes(route.path))

const cartCount = computed(() => {
  const count = cartStore.cartCount
  return count > 0 ? (count > 99 ? '99+' : String(count)) : ''
})

const tabs = [
  { path: '/', label: '首页', icon: 'wap-home-o' },
  { path: '/category', label: '分类', icon: 'apps-o' },
  { path: '/cart', label: '购物车', icon: 'shopping-cart-o' },
  { path: '/profile', label: '我的', icon: 'user-o' }
]

const isActive = (path: string) => route.path === path

const transitionName = computed(() => (route.meta.transition as string) || 'clay')
</script>

<style scoped>
.tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 999;
  background: rgba(255, 255, 255, 0.88);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  border-top: 1px solid var(--glass-border);
  box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.06);
  padding-bottom: env(safe-area-inset-bottom);
}

.tab-bar__inner {
  display: flex;
  height: 56px;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  text-decoration: none;
  color: var(--glass-text-muted);
  transition: all var(--glass-transition-fast);
}

.tab-icon-wrap {
  position: relative;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.tab-item--active {
  color: var(--glass-primary);
}

.tab-item--active .tab-icon-wrap {
  transform: scale(1.1);
}

.tab-badge {
  position: absolute;
  top: -8px;
  right: -12px;
  min-width: 18px;
  height: 18px;
  padding: 0 4px;
  font-size: 10px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #EF4444, #DC2626);
  border-radius: 9px;
  line-height: 18px;
  text-align: center;
  box-shadow: 0 2px 6px rgba(239, 68, 68, 0.3);
}

.tab-label {
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.tab-item--active .tab-label {
  font-weight: 700;
}
</style>
