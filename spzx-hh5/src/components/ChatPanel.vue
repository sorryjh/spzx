<template>
  <Transition name="chat-panel">
    <div v-if="aiStore.isChatOpen" class="chat-panel">
      <div class="chat-panel__header">
        <div class="chat-panel__header-left">
          <div class="chat-panel__ai-avatar">
            <van-icon name="service-o" size="16" color="#fff" />
          </div>
          <div>
            <h3 class="chat-panel__title">AI 智能客服</h3>
            <span class="chat-panel__subtitle">MiMo 为您服务</span>
          </div>
        </div>
        <div class="chat-panel__header-right">
          <van-icon
            name="delete-o"
            size="18"
            class="chat-panel__header-btn"
            @click="handleClear"
          />
          <van-icon
            name="cross"
            size="20"
            class="chat-panel__header-btn"
            @click="aiStore.closeChat()"
          />
        </div>
      </div>

      <div ref="messageListRef" class="chat-panel__messages">
        <div v-if="!aiStore.hasMessages" class="chat-panel__welcome">
          <div class="chat-panel__welcome-icon">
            <van-icon name="service-o" size="36" color="#CA8A04" />
          </div>
          <p class="chat-panel__welcome-text">你好！我是尚品甄选的AI客服</p>
          <p class="chat-panel__welcome-hint">有什么可以帮您的？</p>
          <div class="chat-panel__quick-tags">
            <span
              v-for="tag in quickTags"
              :key="tag"
              class="chat-panel__tag"
              @click="handleQuickTag(tag)"
            >{{ tag }}</span>
          </div>
        </div>
        <ChatMessageItem
          v-for="msg in aiStore.messages"
          :key="msg.id"
          :message="msg"
          :is-loading="aiStore.isLoading"
        />
        <div v-if="aiStore.isLoading && lastMessage?.role === 'user'" class="chat-panel__typing">
          <div class="chat-panel__typing-dots">
            <span></span><span></span><span></span>
          </div>
        </div>
      </div>

      <div class="chat-panel__input-area">
        <input
          v-model="inputText"
          class="chat-panel__input"
          placeholder="输入您的问题..."
          :disabled="aiStore.isLoading"
          @keydown.enter.prevent="handleSend"
        />
        <button
          class="chat-panel__send-btn"
          :class="{ 'chat-panel__send-btn--active': canSend }"
          :disabled="!canSend"
          @click="handleSend"
        >
          <van-icon name="arrow-up" size="18" />
        </button>
      </div>
    </div>
  </Transition>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick } from 'vue'
import { useAiStore } from '../store/ai'
import { useAiChat } from '../composables/useAiChat'
import { fetchHistory } from '../api/ai'
import { showConfirmDialog } from 'vant'
import ChatMessageItem from './ChatMessage.vue'

const aiStore = useAiStore()
const { sendMessage } = useAiChat()

const inputText = ref('')
const messageListRef = ref<HTMLElement>()
const historyLoaded = ref(false)

const quickTags = [
  '怎么查看订单？',
  '优惠券怎么用？',
  '如何退换货？',
  '怎么收藏商品？'
]

const canSend = computed(() => inputText.value.trim().length > 0 && !aiStore.isLoading)

const lastMessage = computed(() => {
  const msgs = aiStore.messages
  return msgs.length > 0 ? msgs[msgs.length - 1] : null
})

async function handleSend() {
  if (!canSend.value) return
  const text = inputText.value
  inputText.value = ''
  await sendMessage(text)
}

function handleQuickTag(tag: string) {
  inputText.value = tag
  handleSend()
}

async function handleClear() {
  try {
    await showConfirmDialog({ title: '清空对话', message: '确定要清空所有对话记录吗？' })
    aiStore.clearMessages()
    historyLoaded.value = false
  } catch {}
}

watch(
  () => aiStore.messages.length,
  () => {
    nextTick(() => {
      if (messageListRef.value) {
        messageListRef.value.scrollTop = messageListRef.value.scrollHeight
      }
    })
  }
)

watch(
  () => lastMessage.value?.content,
  () => {
    nextTick(() => {
      if (messageListRef.value) {
        messageListRef.value.scrollTop = messageListRef.value.scrollHeight
      }
    })
  }
)

watch(
  () => aiStore.isChatOpen,
  async (isOpen) => {
    if (isOpen && !aiStore.hasMessages && !historyLoaded.value) {
      try {
        const backendHistory = await fetchHistory()
        if (backendHistory.length > 0) {
          aiStore.syncFromBackend(backendHistory)
        }
        historyLoaded.value = true
      } catch {
        historyLoaded.value = true
      }
    }
  }
)
</script>

<style scoped>
.chat-panel {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  top: 0;
  z-index: 2000;
  display: flex;
  flex-direction: column;
  background: #FAFAF9;
}

.chat-panel-enter-active,
.chat-panel-leave-active {
  transition: transform 0.35s cubic-bezier(0.4, 0, 0.2, 1), opacity 0.25s ease;
}

.chat-panel-enter-from,
.chat-panel-leave-to {
  transform: translateY(100%);
  opacity: 0;
}

.chat-panel__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  padding-top: calc(12px + env(safe-area-inset-top));
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px) saturate(1.6);
  border-bottom: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  flex-shrink: 0;
}

.chat-panel__header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chat-panel__ai-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(202, 138, 4, 0.25);
}

.chat-panel__title {
  font-size: 15px;
  font-weight: 700;
  color: #1C1917;
  margin: 0;
}

.chat-panel__subtitle {
  font-size: 11px;
  color: #A8A29E;
}

.chat-panel__header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.chat-panel__header-btn {
  color: #78716C;
  cursor: pointer;
  padding: 4px;
  transition: color 0.2s;
}

.chat-panel__header-btn:active {
  color: #1C1917;
}

.chat-panel__messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px 0;
  -webkit-overflow-scrolling: touch;
}

.chat-panel__welcome {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 24px 20px;
}

.chat-panel__welcome-icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: rgba(202, 138, 4, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}

.chat-panel__welcome-text {
  font-size: 17px;
  font-weight: 600;
  color: #1C1917;
  margin: 0 0 4px;
}

.chat-panel__welcome-hint {
  font-size: 13px;
  color: #A8A29E;
  margin: 0 0 20px;
}

.chat-panel__quick-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.chat-panel__tag {
  padding: 8px 14px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(202, 138, 4, 0.12);
  border-radius: 20px;
  font-size: 13px;
  color: #57534E;
  cursor: pointer;
  transition: all 0.2s;
}

.chat-panel__tag:active {
  background: rgba(202, 138, 4, 0.08);
  border-color: rgba(202, 138, 4, 0.25);
  color: var(--glass-primary);
}

.chat-panel__typing {
  padding: 0 24px;
}

.chat-panel__typing-dots {
  display: inline-flex;
  gap: 4px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.85);
  border-radius: 16px;
  border-bottom-left-radius: 4px;
}

.chat-panel__typing-dots span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #A8A29E;
  animation: typing 1.4s infinite;
}

.chat-panel__typing-dots span:nth-child(2) {
  animation-delay: 0.2s;
}

.chat-panel__typing-dots span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% { transform: translateY(0); opacity: 0.4; }
  30% { transform: translateY(-4px); opacity: 1; }
}

.chat-panel__input-area {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  padding-bottom: calc(10px + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px) saturate(1.6);
  border-top: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.04);
  flex-shrink: 0;
}

.chat-panel__input {
  flex: 1;
  height: 40px;
  padding: 0 14px;
  background: #F5F5F4;
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-radius: 20px;
  font-size: 14px;
  color: #1C1917;
  outline: none;
  transition: all 0.2s;
}

.chat-panel__input:focus {
  background: #fff;
  border-color: rgba(202, 138, 4, 0.3);
  box-shadow: 0 0 0 2px rgba(202, 138, 4, 0.08);
}

.chat-panel__input::placeholder {
  color: #A8A29E;
}

.chat-panel__send-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: none;
  background: #D6D3D1;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: not-allowed;
  transition: all 0.25s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  flex-shrink: 0;
}

.chat-panel__send-btn--active {
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  cursor: pointer;
  box-shadow: 0 2px 10px rgba(202, 138, 4, 0.3);
}

.chat-panel__send-btn--active:active {
  transform: scale(0.92);
}
</style>
