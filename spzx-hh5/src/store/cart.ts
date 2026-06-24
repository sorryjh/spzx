import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {
  getCartList,
  addToCart as addToCartApi,
  deleteCartItem,
  checkCart as checkCartApi,
  allCheckCart as allCheckCartApi,
  clearCart as clearCartApi
} from '../api/cart'

export const useCartStore = defineStore('cart', () => {
  const cartList = ref<any[]>([])

  const cartTotal = computed(() => cartList.value.reduce((sum, item) => sum + item.skuNum, 0))
  const checkedTotal = computed(() => cartList.value.filter(item => item.isChecked === 1).reduce((sum, item) => sum + item.skuNum, 0))
  const checkedAmount = computed(() =>
    cartList.value
      .filter(item => item.isChecked === 1)
      .reduce((sum, item) => sum + (item.cartPrice || item.skuPrice || 0) * item.skuNum, 0)
  )
  const cartCount = computed(() => cartList.value.reduce((sum, item) => sum + item.skuNum, 0))

  async function fetchCartList() {
    try {
      const res = await getCartList()
      cartList.value = Array.isArray(res) ? res : (res?.list || [])
    } catch {
      cartList.value = []
    }
  }

  async function addToCart(skuId: number, skuNum: number) {
    await addToCartApi(skuId, skuNum)
    await fetchCartList()
  }

  async function deleteItem(skuId: number) {
    await deleteCartItem(skuId)
    await fetchCartList()
  }

  async function toggleCheck(skuId: number, isChecked: boolean) {
    await checkCartApi(skuId, isChecked ? 1 : 0)
    await fetchCartList()
  }

  async function toggleAllCheck(isChecked: boolean) {
    await allCheckCartApi(isChecked ? 1 : 0)
    await fetchCartList()
  }

  async function clearCartItems() {
    await clearCartApi()
    await fetchCartList()
  }

  return {
    cartList,
    cartTotal,
    checkedTotal,
    checkedAmount,
    cartCount,
    fetchCartList,
    addToCart,
    deleteItem,
    toggleCheck,
    toggleAllCheck,
    clearCartItems
  }
})
