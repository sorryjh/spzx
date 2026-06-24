<template>
  <div class="floating-ai" :class="{ 'floating-ai--hidden': isHidden }">
    <button class="floating-ai__btn" @click="handleClick">
      <van-icon :name="aiStore.isChatOpen ? 'cross' : 'service-o'" size="22" />
      <span v-if="!aiStore.isChatOpen" class="floating-ai__pulse"></span>
    </button>
  </div>
  <ChatPanel />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAiStore } from '../store/ai'
import { useUserStore } from '../store/user'
import ChatPanel from './ChatPanel.vue'
import { showToast } from 'vant'

const aiStore = useAiStore()
const userStore = useUserStore()
const route = useRoute()

const HIDDEN_ROUTES = ['/login', '/register']
const isHidden = computed(() => HIDDEN_ROUTES.includes(route.path))

function handleClick() {
  if (!userStore.isLoggedIn) {
    showToast('请先登录后再使用AI客服')
    return
  }
  aiStore.toggleChat()
}
</script>

<style scoped>
.floating-ai {
  position: fixed;
  bottom: calc(76px + env(safe-area-inset-bottom));
  right: 16px;
  z-index: 1500;
  transition: opacity 0.3s, transform 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.floating-ai--hidden {
  opacity: 0;
  transform: scale(0.5);
  pointer-events: none;
}

.floating-ai__btn {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  border: none;
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(202, 138, 4, 0.3), 0 2px 6px rgba(0, 0, 0, 0.1);
  position: relative;
  transition: transform 0.25s cubic-bezier(0.175, 0.885, 0.32, 1.275), box-shadow 0.25s;
}

.floating-ai__btn:active {
  transform: scale(0.9);
  box-shadow: 0 2px 8px rgba(202, 138, 4, 0.2);
}

.floating-ai__pulse {
  position: absolute;
  inset: -3px;
  border-radius: 50%;
  border: 2px solid var(--glass-primary);
  opacity: 0;
  animation: pulse 2.5s ease-out infinite;
}

@keyframes pulse {
  0% {
    transform: scale(1);
    opacity: 0.6;
  }
  100% {
    transform: scale(1.4);
    opacity: 0;
  }
}
</style>
