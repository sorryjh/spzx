export function formatPrice(price: number | string): string {
  const num = typeof price === 'string' ? parseFloat(price) : price
  if (isNaN(num)) return '¥0.00'
  return `¥${num.toFixed(2)}`
}

export function formatDate(dateStr: string, separator = '-'): string {
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return ''
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}${separator}${m}${separator}${d}`
}

export function resolveImgUrl(url: string | undefined | null): string {
  if (!url) return ''
  if (url.startsWith('data:')) return url
  if (url.startsWith('http://localhost:9001/')) {
    return url.replace('http://localhost:9001/', 'http://192.168.252.132:9001/')
  }
  return url
}

export function debounce<T extends (...args: any[]) => any>(fn: T, delay: number) {
  let timer: ReturnType<typeof setTimeout> | null = null
  return (...args: Parameters<T>) => {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => fn(...args), delay)
  }
}

export function throttle<T extends (...args: any[]) => any>(fn: T, delay: number) {
  let last = 0
  return (...args: Parameters<T>) => {
    const now = Date.now()
    if (now - last >= delay) {
      last = now
      fn(...args)
    }
  }
}
