import { useAiStore } from '../store/ai'
import { chatStream } from '../api/ai'

export function useAiChat() {
  const aiStore = useAiStore()

  async function sendMessage(content: string) {
    if (!content.trim() || aiStore.isLoading) return

    const message = content.trim()
    aiStore.addUserMessage(message)
    aiStore.isLoading = true

    const assistantId = aiStore.startAssistantMessage()

    chatStream(
      message,
      (chunk) => {
        aiStore.appendToMessage(assistantId, chunk)
      },
      () => {
        aiStore.isLoading = false
      },
      (error) => {
        aiStore.isLoading = false
        aiStore.appendToMessage(assistantId, `\n\n⚠️ ${error}`)
      }
    )
  }

  return {
    sendMessage
  }
}
