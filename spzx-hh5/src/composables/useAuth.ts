import { useUserStore } from '../store/user'
import router from '../router'

export function useAuth() {
  const userStore = useUserStore()

  function checkLogin(): boolean {
    if (!userStore.isLoggedIn) {
      router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
      return false
    }
    return true
  }

  function requireAuth<T extends (...args: any[]) => any>(fn: T) {
    return (...args: Parameters<T>): ReturnType<T> | undefined => {
      if (!checkLogin()) return
      return fn(...args)
    }
  }

  return { checkLogin, requireAuth }
}
