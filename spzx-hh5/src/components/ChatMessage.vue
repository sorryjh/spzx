<template>
  <div class="chat-msg" :class="[`chat-msg--${message.role}`]">
    <div v-if="message.role === 'assistant'" class="chat-msg__avatar">
      <van-icon name="service-o" size="18" color="#fff" />
    </div>
    <div class="chat-msg__bubble" :class="[`chat-msg__bubble--${message.role}`]">
      <div v-if="message.role === 'error'" class="chat-msg__error">
        <van-icon name="warning-o" size="14" />
        <span>{{ message.content }}</span>
      </div>
      <div v-else class="chat-msg__text">
        <span v-html="formattedContent"></span>
        <span v-if="isLoading && message.role === 'assistant' && !message.content" class="chat-msg__cursor"></span>
      </div>
    </div>
    <div v-if="message.role === 'user'" class="chat-msg__avatar chat-msg__avatar--user">
      <van-icon name="user-o" size="18" color="#fff" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { ChatMessage } from '../store/ai'

const props = defineProps<{
  message: ChatMessage
  isLoading?: boolean
}>()

const formattedContent = computed(() => {
  return props.message.content
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
})
</script>

<style scoped>
.chat-msg {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 16px;
  padding: 0 12px;
}

.chat-msg--user {
  justify-content: flex-end;
}

.chat-msg--assistant {
  justify-content: flex-start;
}

.chat-msg--error {
  justify-content: center;
}

.chat-msg__avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(202, 138, 4, 0.2);
}

.chat-msg__avatar--user {
  background: linear-gradient(135deg, #8B5CF6, #7C3AED);
  box-shadow: 0 2px 8px rgba(139, 92, 246, 0.2);
}

.chat-msg__bubble {
  max-width: 75%;
  padding: 10px 14px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
  position: relative;
}

.chat-msg__bubble--assistant {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  color: #1C1917;
  border-bottom-left-radius: 4px;
}

.chat-msg__bubble--user {
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  color: #fff;
  box-shadow: 0 2px 12px rgba(202, 138, 4, 0.2);
  border-bottom-right-radius: 4px;
}

.chat-msg__bubble--error {
  background: rgba(239, 68, 68, 0.08);
  border: 1px solid rgba(239, 68, 68, 0.15);
  max-width: 85%;
}

.chat-msg__error {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #EF4444;
  font-size: 13px;
}

.chat-msg__text {
  white-space: pre-wrap;
}

.chat-msg__text :deep(strong) {
  font-weight: 600;
}

.chat-msg__cursor {
  display: inline-block;
  width: 2px;
  height: 14px;
  background: var(--glass-primary);
  margin-left: 2px;
  vertical-align: text-bottom;
  animation: blink 0.8s step-end infinite;
}

@keyframes blink {
  50% { opacity: 0; }
}
</style>
