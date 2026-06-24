import { defineStore } from 'pinia'
import { ref, computed, watch } from 'vue'

export interface ChatMessage {
  id: string
  role: 'user' | 'assistant' | 'error'
  content: string
  timestamp: number
}

const STORAGE_KEY = 'spzx_ai_chat_messages'

function loadFromStorage(): ChatMessage[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? JSON.parse(raw) : []
  } catch {
    return []
  }
}

function saveToStorage(msgs: ChatMessage[]) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(msgs))
  } catch {}
}

export const useAiStore = defineStore('ai', () => {
  const messages = ref<ChatMessage[]>(loadFromStorage())
  const isChatOpen = ref(false)
  const isLoading = ref(false)

  const hasMessages = computed(() => messages.value.length > 0)

  watch(messages, (val) => {
    saveToStorage(val)
  }, { deep: true })

  function toggleChat() {
    isChatOpen.value = !isChatOpen.value
  }

  function openChat() {
    isChatOpen.value = true
  }

  function closeChat() {
    isChatOpen.value = false
  }

  function addUserMessage(content: string) {
    messages.value.push({
      id: `user-${Date.now()}`,
      role: 'user',
      content,
      timestamp: Date.now()
    })
  }

  function startAssistantMessage() {
    const id = `assistant-${Date.now()}`
    messages.value.push({
      id,
      role: 'assistant',
      content: '',
      timestamp: Date.now()
    })
    return id
  }

  function appendToMessage(id: string, content: string) {
    const msg = messages.value.find(m => m.id === id)
    if (msg) {
      msg.content += content
    }
  }

  function addErrorMessage(content: string) {
    messages.value.push({
      id: `error-${Date.now()}`,
      role: 'error',
      content,
      timestamp: Date.now()
    })
  }

  function clearMessages() {
    messages.value = []
  }

  function syncFromBackend(backendMessages: Array<{ role: string; content: string }>) {
    const localMsgs = messages.value
    if (backendMessages.length <= localMsgs.length) return

    messages.value = backendMessages.map((m, i) => ({
      id: `sync-${i}-${Date.now()}`,
      role: m.role as 'user' | 'assistant',
      content: m.content,
      timestamp: Date.now()
    }))
  }

  return {
    messages,
    isChatOpen,
    isLoading,
    hasMessages,
    toggleChat,
    openChat,
    closeChat,
    addUserMessage,
    startAssistantMessage,
    appendToMessage,
    addErrorMessage,
    clearMessages,
    syncFromBackend
  }
})
