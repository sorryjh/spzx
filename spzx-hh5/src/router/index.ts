import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '../store/user'

declare module 'vue-router' {
  interface RouteMeta {
    transition?: string
    requiresAuth?: boolean
  }
}

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { transition: 'clay' },
  },
  {
    path: '/category',
    name: 'Category',
    component: () => import('../views/Category.vue'),
    meta: { transition: 'clay' },
  },
  {
    path: '/product/list',
    name: 'ProductList',
    component: () => import('../views/ProductList.vue'),
    meta: { transition: 'clay' },
  },
  {
    path: '/product/:skuId',
    name: 'ProductDetail',
    component: () => import('../views/ProductDetail.vue'),
    meta: { transition: 'clay' },
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('../views/Cart.vue'),
    meta: { transition: 'clay', requiresAuth: true },
  },
  {
    path: '/order/confirm',
    name: 'OrderConfirm',
    component: () => import('../views/OrderConfirm.vue'),
    meta: { transition: 'clay', requiresAuth: true },
  },
  {
    path: '/order/list',
    name: 'OrderList',
    component: () => import('../views/OrderList.vue'),
    meta: { transition: 'clay', requiresAuth: true },
  },
  {
    path: '/order/:orderNo',
    name: 'OrderDetail',
    component: () => import('../views/OrderDetail.vue'),
    meta: { transition: 'clay', requiresAuth: true },
  },
  {
    path: '/pay/:orderNo',
    name: 'Pay',
    component: () => import('../views/Pay.vue'),
    meta: { transition: 'clay', requiresAuth: true },
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { transition: 'clay' },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { transition: 'clay' },
  },
  {
    path: '/profile',
    name: 'User',
    component: () => import('../views/Profile.vue'),
    meta: { transition: 'clay', requiresAuth: true },
  },
  {
    path: '/address',
    name: 'UserAddress',
    component: () => import('../views/Address.vue'),
    meta: { transition: 'clay', requiresAuth: true },
  },
  {
    path: '/favorite',
    name: 'Favorite',
    component: () => import('../views/Favorite.vue'),
    meta: { transition: 'clay', requiresAuth: true },
  },
  {
    path: '/browseHistory',
    name: 'BrowseHistory',
    component: () => import('../views/BrowseHistory.vue'),
    meta: { transition: 'clay', requiresAuth: true },
  },
  {
    path: '/coupon',
    name: 'Coupon',
    component: () => import('../views/Coupon.vue'),
    meta: { transition: 'clay', requiresAuth: true },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(_to, _from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    }
    return { top: 0 }
  },
})

router.beforeEach((to, _from, next) => {
  if (to.meta.requiresAuth) {
    const userStore = useUserStore()
    if (!userStore.isLoggedIn) {
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }
  }
  next()
})

export default router
