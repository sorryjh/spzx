export function chatStream(
  message: string,
  onChunk: (content: string) => void,
  onDone: () => void,
  onError: (error: string) => void
): AbortController {
  const controller = new AbortController()
  const token = localStorage.getItem('token') || ''

  fetch(`http://192.168.252.132:8500/api/user/ai/auth/chat?message=${encodeURIComponent(message)}`, {
    method: 'GET',
    headers: { token },
    signal: controller.signal
  }).then(async (response) => {
    if (!response.ok) {
      onError('请求失败，请稍后重试')
      return
    }

    const reader = response.body?.getReader()
    if (!reader) {
      onError('不支持流式响应')
      return
    }

    const decoder = new TextDecoder()
    let buffer = ''

    try {
      while (true) {
        const { done, value } = await reader.read()
        if (done) break

        buffer += decoder.decode(value, { stream: true })
        const lines = buffer.split('\n')
        buffer = lines.pop() || ''

        for (const line of lines) {
          if (line.startsWith('event:')) {
            continue
          }
          if (line.startsWith('data:')) {
            const data = line.substring(5).trim()
            if (data === '[DONE]') {
              onDone()
              return
            }
            try {
              const parsed = JSON.parse(data)
              if (parsed.content) {
                onChunk(parsed.content)
              } else if (parsed.error) {
                onError(parsed.error)
                return
              }
            } catch {}
          }
        }
      }
      onDone()
    } catch (err: any) {
      if (err.name !== 'AbortError') {
        onError('连接中断')
      }
    }
  }).catch((err) => {
    if (err.name !== 'AbortError') {
      onError('网络连接失败')
    }
  })

  return controller
}

export async function fetchHistory(): Promise<Array<{ role: string; content: string }>> {
  const token = localStorage.getItem('token') || ''
  const response = await fetch('http://192.168.252.132:8500/api/user/ai/auth/history', {
    headers: { token }
  })
  if (!response.ok) return []
  return response.json()
}
