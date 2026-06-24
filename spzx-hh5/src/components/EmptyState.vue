<template>
  <div class="empty-state">
    <div class="empty-state__illustration">
      <svg
        v-if="type === 'cart'"
        class="empty-svg"
        viewBox="0 0 120 120"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
      >
        <circle cx="60" cy="60" r="50" fill="rgba(202,138,4,0.06)" />
        <path
          d="M30 45h60l-6 35H36L30 45z"
          stroke="var(--glass-primary)"
          stroke-width="2.5"
          stroke-linecap="round"
          stroke-linejoin="round"
          fill="rgba(202,138,4,0.08)"
        />
        <circle cx="42" cy="90" r="4" fill="var(--glass-primary)" opacity="0.6" />
        <circle cx="74" cy="90" r="4" fill="var(--glass-primary)" opacity="0.6" />
        <path
          d="M35 45L28 35"
          stroke="var(--glass-primary)"
          stroke-width="2.5"
          stroke-linecap="round"
        />
        <path
          d="M55 58v18M46 67h18"
          stroke="var(--glass-primary)"
          stroke-width="2"
          stroke-linecap="round"
          opacity="0.5"
        />
      </svg>

      <svg
        v-else-if="type === 'order'"
        class="empty-svg"
        viewBox="0 0 120 120"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
      >
        <circle cx="60" cy="60" r="50" fill="rgba(202,138,4,0.06)" />
        <rect
          x="35" y="28" width="50" height="64" rx="6"
          stroke="var(--glass-primary)"
          stroke-width="2.5"
          fill="rgba(202,138,4,0.08)"
        />
        <line x1="45" y1="45" x2="75" y2="45" stroke="var(--glass-primary)" stroke-width="2" stroke-linecap="round" opacity="0.5" />
        <line x1="45" y1="55" x2="70" y2="55" stroke="var(--glass-primary)" stroke-width="2" stroke-linecap="round" opacity="0.4" />
        <line x1="45" y1="65" x2="65" y2="65" stroke="var(--glass-primary)" stroke-width="2" stroke-linecap="round" opacity="0.3" />
        <circle cx="60" cy="80" r="3" fill="var(--glass-primary)" opacity="0.3" />
      </svg>

      <svg
        v-else-if="type === 'address'"
        class="empty-svg"
        viewBox="0 0 120 120"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
      >
        <circle cx="60" cy="60" r="50" fill="rgba(202,138,4,0.06)" />
        <path
          d="M60 30c-13.255 0-24 10.745-24 24 0 18 24 36 24 36s24-18 24-36c0-13.255-10.745-24-24-24z"
          stroke="var(--glass-primary)"
          stroke-width="2.5"
          fill="rgba(202,138,4,0.08)"
          stroke-linejoin="round"
        />
        <circle cx="60" cy="54" r="8" stroke="var(--glass-primary)" stroke-width="2" fill="none" opacity="0.5" />
      </svg>

      <svg
        v-else
        class="empty-svg"
        viewBox="0 0 120 120"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
      >
        <circle cx="60" cy="60" r="50" fill="rgba(202,138,4,0.06)" />
        <circle
          cx="54" cy="54" r="20"
          stroke="var(--glass-primary)"
          stroke-width="2.5"
          fill="rgba(202,138,4,0.08)"
        />
        <line
          x1="69" y1="69" x2="85" y2="85"
          stroke="var(--glass-primary)"
          stroke-width="3"
          stroke-linecap="round"
        />
        <line
          x1="48" y1="54" x2="60" y2="54"
          stroke="var(--glass-primary)"
          stroke-width="2"
          stroke-linecap="round"
          opacity="0.4"
        />
      </svg>
    </div>

    <div class="empty-state__text">{{ displayText }}</div>
    <div class="empty-state__slot">
      <slot />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

type EmptyType = 'cart' | 'order' | 'address' | 'search'

const props = withDefaults(defineProps<{
  type?: EmptyType
  text?: string
}>(), {
  type: 'search',
})

const DEFAULT_TEXT: Record<EmptyType, string> = {
  cart: '购物车还是空的',
  order: '暂无订单',
  address: '暂无收货地址',
  search: '没有找到相关内容',
}

const displayText = computed(() => props.text || DEFAULT_TEXT[props.type])
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--glass-spacing-xxl) var(--glass-spacing-lg);
  animation: fadeIn 0.5s ease both;
}

.empty-state__illustration {
  width: 120px;
  height: 120px;
  margin-bottom: var(--glass-spacing-lg);
  animation: floatSlow 3s ease-in-out infinite;
}

.empty-svg {
  width: 100%;
  height: 100%;
}

.empty-state__text {
  font-size: var(--glass-font-lg);
  font-weight: 500;
  color: var(--glass-text-muted);
  text-align: center;
  margin-bottom: var(--glass-spacing-lg);
}

.empty-state__slot {
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
