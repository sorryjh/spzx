<template>
  <div class="order-list">
    <van-nav-bar title="我的订单" left-arrow @click-left="router.back()" />

    <van-tabs v-model:active="activeTab" class="order-list__tabs" @change="onTabChange">
      <van-tab :title="tab.label" :name="tab.value" v-for="tab in tabs" :key="tab.value" />
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh" class="order-list__refresh">
      <div class="order-list__content">
        <div
          v-for="(order, index) in orderList"
          :key="order.orderNo || index"
          class="order-card glass-card"
          :style="{ animationDelay: `${index * 0.06}s` }"
        >
          <div class="order-card__header" @click="goDetail(order.orderNo)">
            <span class="order-card__no">订单号：{{ order.orderNo }}</span>
            <span class="order-card__status" :class="statusClass(order.orderStatus)">
              {{ statusText(order.orderStatus) }}
            </span>
          </div>

          <div class="order-card__items" @click="goDetail(order.orderNo)">
            <div
              v-for="(item, i) in (order.orderItemList || order.orderDetailList || [])"
              :key="i"
              class="order-card__item"
            >
              <img
                :src="resolveImgUrl(item.thumbImg || item.imgUrl)"
                class="order-card__img"
              />
              <div class="order-card__item-info">
                <div class="order-card__item-name">{{ item.skuName }}</div>
              </div>
              <div class="order-card__item-right">
                <div class="order-card__item-price">¥{{ item.skuPrice }}</div>
                <div class="order-card__item-num">x{{ item.skuNum }}</div>
              </div>
            </div>
          </div>

          <div class="order-card__footer">
            <div class="order-card__total">
              共{{ order.totalNum || totalNum(order) }}件 合计：
              <span class="order-card__amount">¥{{ (order.originalTotalAmount || order.totalAmount || 0).toFixed(2) }}</span>
            </div>
            <div class="order-card__actions">
              <van-button
                v-if="order.orderStatus === 0"
                type="primary"
                size="small"
                round
                class="order-card__btn"
                @click.stop="goPay(order.orderNo)"
              >
                去付款
              </van-button>
              <van-button
                v-if="order.orderStatus === 2"
                type="primary"
                size="small"
                round
                class="order-card__btn"
                @click.stop="goDetail(order.orderNo)"
              >
                确认收货
              </van-button>
              <van-button
                size="small"
                round
                plain
                class="order-card__btn-ghost"
                @click.stop="goDetail(order.orderNo)"
              >
                查看详情
              </van-button>
            </div>
          </div>
        </div>

        <van-loading v-if="loading" class="order-list__loading" />

        <div v-if="finished && orderList.length" class="order-list__finished">
          — 没有更多了 —
        </div>

        <van-empty
          v-if="!loading && !orderList.length"
          description="暂无订单"
          image="search"
        />
      </div>
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getOrderList } from '../api/order'
import { resolveImgUrl } from '../utils'

const router = useRouter()
const route = useRoute()

interface TabItem {
  label: string
  value: number | undefined
}

const tabs: TabItem[] = [
  { label: '全部', value: undefined },
  { label: '待付款', value: 0 },
  { label: '待发货', value: 1 },
  { label: '已发货', value: 2 },
  { label: '已完成', value: 3 },
]

const activeTab = ref<number | undefined>(undefined)
const orderList = ref<any[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const page = ref(1)
const limit = 10

function statusText(status: number): string {
  const map: Record<string, string> = {
    0: '待付款',
    1: '待发货',
    2: '已发货',
    3: '已完成',
    '-1': '已取消',
  }
  return map[String(status)] || '未知'
}

function statusClass(status: number): string {
  const map: Record<string, string> = {
    0: 'status--pending',
    1: 'status--processing',
    2: 'status--shipped',
    3: 'status--done',
    '-1': 'status--cancelled',
  }
  return map[String(status)] || ''
}

function totalNum(order: any): number {
  const items = order.orderItemList || order.orderDetailList || []
  return items.reduce((s: number, i: any) => s + (i.skuNum || 0), 0)
}

async function loadOrders(reset = false) {
  if (reset) {
    page.value = 1
    finished.value = false
    orderList.value = []
  }
  if (finished.value) return
  loading.value = true
  try {
    const res = await getOrderList(page.value, limit, activeTab.value)
    const list = Array.isArray(res) ? res : (res?.records || res?.list || [])
    if (reset) {
      orderList.value = list
    } else {
      orderList.value.push(...list)
    }
    if (list.length < limit) {
      finished.value = true
    } else {
      page.value++
    }
  } catch {
    finished.value = true
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function onTabChange() {
  loadOrders(true)
}

function onRefresh() {
  loadOrders(true)
}

function goDetail(orderNo: string) {
  router.push(`/order/${orderNo}`)
}

function goPay(orderNo: string) {
  router.push(`/pay/${orderNo}`)
}

onMounted(() => {
  const statusQuery = route.query.status
  if (statusQuery !== undefined) {
    const val = Number(statusQuery)
    activeTab.value = isNaN(val) ? undefined : val
  }
  loadOrders(true)
})

window.addEventListener('scroll', () => {
  const { scrollTop, scrollHeight, clientHeight } = document.documentElement
  if (scrollHeight - scrollTop - clientHeight < 100 && !loading.value && !finished.value) {
    loadOrders()
  }
})
</script>

<style scoped>
.order-list {
  min-height: 100vh;
  background: var(--glass-bg);
}

.order-list__tabs {
  position: sticky;
  top: 0;
  z-index: 10;
  background: rgba(250, 250, 249, 0.95);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy));
  backdrop-filter: blur(var(--glass-blur-heavy));
}

.order-list__refresh {
  min-height: calc(100vh - 100px);
}

.order-list__content {
  padding: var(--glass-spacing-md);
  display: flex;
  flex-direction: column;
  gap: var(--glass-spacing-md);
}

.order-card {
  padding: var(--glass-spacing-lg);
  animation: cardEnter 0.45s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.order-card__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--glass-spacing-md);
  cursor: pointer;
}

.order-card__no {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
  font-family: var(--glass-font-family-heading);
  letter-spacing: 0.3px;
}

.order-card__status {
  font-size: var(--glass-font-sm);
  font-weight: 700;
  letter-spacing: 0.5px;
}

.status--pending {
  color: var(--glass-primary);
}

.status--processing {
  color: #3B82F6;
}

.status--shipped {
  color: #8B5CF6;
}

.status--done {
  color: #22C55E;
}

.status--cancelled {
  color: var(--glass-text-muted);
}

.order-card__items {
  cursor: pointer;
}

.order-card__item {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-md);
  padding: var(--glass-spacing-sm) 0;
}

.order-card__item + .order-card__item {
  border-top: 1px solid rgba(0, 0, 0, 0.04);
}

.order-card__img {
  width: 64px;
  height: 64px;
  flex-shrink: 0;
  border-radius: var(--glass-radius-sm);
  overflow: hidden;
}

.order-card__item-info {
  flex: 1;
  min-width: 0;
}

.order-card__item-name {
  font-size: var(--glass-font-md);
  font-weight: 600;
  color: var(--glass-text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-card__item-spec {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
  margin-top: 2px;
}

.order-card__item-right {
  text-align: right;
  flex-shrink: 0;
}

.order-card__item-price {
  font-size: var(--glass-font-md);
  font-weight: 700;
  color: var(--glass-text);
}

.order-card__item-num {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
  margin-top: 2px;
}

.order-card__footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: var(--glass-spacing-md);
  padding-top: var(--glass-spacing-md);
  border-top: 1px solid rgba(0, 0, 0, 0.04);
}

.order-card__total {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-secondary);
}

.order-card__amount {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  font-family: var(--glass-font-family-heading);
  color: var(--glass-primary-dark);
}

.order-card__actions {
  display: flex;
  gap: var(--glass-spacing-sm);
}

.order-card__btn {
  min-width: 72px;
  height: 32px;
  font-size: var(--glass-font-sm);
}

.order-card__btn-ghost {
  min-width: 72px;
  height: 32px;
  font-size: var(--glass-font-sm);
  border-color: rgba(0, 0, 0, 0.12);
  color: var(--glass-text-secondary);
}

.order-list__loading {
  display: flex;
  justify-content: center;
  padding: var(--glass-spacing-xl) 0;
}

.order-list__finished {
  text-align: center;
  padding: var(--glass-spacing-xl) 0;
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
  letter-spacing: 1px;
}
</style>
