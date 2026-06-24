import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getCurrentUser } from '../api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<Record<string, any> | null>(null)

  const isLoggedIn = computed(() => !!token.value)

  async function login(data: { username: string; password: string }) {
    const res = await loginApi(data)
    const tokenValue = typeof res === 'string' ? res : (res?.token || res?.data || '')
    token.value = tokenValue
    localStorage.setItem('token', tokenValue)
    localStorage.removeItem('coupon_gift_claimed')
  }

  async function register(data: { username: string; password: string; phone: string; code: string; nickName?: string }) {
    await registerApi(data)
  }

  async function getUserInfo() {
    const res = await getCurrentUser()
    userInfo.value = res
  }

  async function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('coupon_gift_claimed')
    const { default: router } = await import('../router')
    router.push('/login')
  }

  return { token, userInfo, isLoggedIn, login, register, getUserInfo, logout }
})
