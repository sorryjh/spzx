<template>
  <div class="order-card glass-card" @click="$router.push(`/order/${order.orderNo}`)">
    <div class="order-card__header">
      <span class="order-card__no">订单号：{{ order.orderNo }}</span>
      <span class="order-card__status" :class="`status--${statusType}`">{{ statusText }}</span>
    </div>

    <div class="order-card__items">
      <div
        v-for="item in displayItems"
        :key="item.skuId || item.id"
        class="order-item"
      >
        <div class="order-item__img">
          <img :src="resolveImgUrl(item.thumbImg || item.imgUrl)" :alt="item.skuName" />
        </div>
        <div class="order-item__info">
          <div class="order-item__name">{{ item.skuName }}</div>
          <div class="order-item__meta">
            <span class="order-item__price">¥{{ formatPrice(item.salePrice || item.price || 0) }}</span>
            <span class="order-item__num">×{{ item.skuNum || item.quantity || 1 }}</span>
          </div>
        </div>
      </div>
      <div v-if="order.orderItemList && order.orderItemList.length > 3" class="order-card__more">
        共{{ order.orderItemList.length }}件商品
      </div>
    </div>

    <div class="order-card__footer">
      <span class="order-card__time">{{ formatTime(order.createTime) }}</span>
      <div class="order-card__total">
        <span class="total-label">合计：</span>
        <span class="total-price">
          <span class="total-symbol">¥</span>{{ formatPrice(order.totalAmount) }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { formatPrice, resolveImgUrl, formatDate } from '../utils'

interface OrderItem {
  id?: number | string
  skuId?: number | string
  thumbImg?: string
  imgUrl?: string
  skuName: string
  salePrice?: number
  price?: number
  skuNum?: number
  quantity?: number
}

interface OrderInfo {
  orderNo: string
  totalAmount: number
  orderStatus?: number
  orderItemList?: OrderItem[]
  createTime?: string
}

const props = defineProps<{
  order: OrderInfo
}>()

const STATUS_MAP: Record<number, { text: string; type: string }> = {
  0: { text: '待付款', type: 'pending' },
  1: { text: '待发货', type: 'processing' },
  2: { text: '已发货', type: 'shipped' },
  3: { text: '已完成', type: 'done' },
  4: { text: '已取消', type: 'cancelled' },
  5: { text: '已退款', type: 'refund' },
}

const statusType = computed(() => STATUS_MAP[props.order.orderStatus ?? 0]?.type || 'pending')
const statusText = computed(() => STATUS_MAP[props.order.orderStatus ?? 0]?.text || '未知')

const displayItems = computed(() => {
  const items = props.order.orderItemList || []
  return items.slice(0, 3)
})

function formatTime(time?: string) {
  if (!time) return ''
  return formatDate(time, '/')
}
</script>

<style scoped>
.order-card {
  padding: var(--glass-spacing-lg);
  margin-bottom: var(--glass-spacing-md);
  cursor: pointer;
  transition: all var(--glass-transition-spring);
  animation: fadeInUp 0.45s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.order-card:active {
  transform: scale(0.985);
  box-shadow: var(--glass-shadow-sm);
}

.order-card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--glass-spacing-md);
}

.order-card__no {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
  font-family: var(--glass-font-family-heading);
}

.order-card__status {
  font-size: var(--glass-font-sm);
  font-weight: 700;
  letter-spacing: 0.3px;
}

.status--pending {
  color: #F59E0B;
}

.status--processing {
  color: var(--glass-primary);
}

.status--shipped {
  color: #3B82F6;
}

.status--done {
  color: #22C55E;
}

.status--cancelled {
  color: var(--glass-text-muted);
}

.status--refund {
  color: #EF4444;
}

.order-card__items {
  display: flex;
  flex-direction: column;
  gap: var(--glass-spacing-md);
  margin-bottom: var(--glass-spacing-md);
}

.order-item {
  display: flex;
  gap: var(--glass-spacing-md);
}

.order-item__img {
  flex-shrink: 0;
  width: 64px;
  height: 64px;
  border-radius: var(--glass-radius-sm);
  overflow: hidden;
  background: var(--glass-bg-elevated);
}

.order-item__img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.order-item__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.order-item__name {
  font-size: var(--glass-font-md);
  font-weight: 500;
  color: var(--glass-text);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.order-item__meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.order-item__price {
  font-size: var(--glass-font-md);
  font-weight: 600;
  color: var(--glass-text);
}

.order-item__num {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
}

.order-card__more {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
  text-align: center;
  padding: var(--glass-spacing-xs) 0;
}

.order-card__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: var(--glass-spacing-md);
  border-top: 1px solid var(--glass-border-subtle);
}

.order-card__time {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
}

.order-card__total {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.total-label {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-secondary);
}

.total-price {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-primary);
  font-family: var(--glass-font-family-heading);
}

.total-symbol {
  font-size: var(--glass-font-sm);
}
</style>
