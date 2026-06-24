import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useTradeStore = defineStore('trade', () => {
  const buyNowTrade = ref<Record<string, any> | null>(null)
  const tradeType = ref<'buynow' | 'cart'>('cart')

  function setBuyNowTrade(trade: Record<string, any>) {
    buyNowTrade.value = trade
    tradeType.value = 'buynow'
  }

  function clearTrade() {
    buyNowTrade.value = null
    tradeType.value = 'cart'
  }

  return { buyNowTrade, tradeType, setBuyNowTrade, clearTrade }
})
