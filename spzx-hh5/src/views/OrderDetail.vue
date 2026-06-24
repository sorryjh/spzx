<template>
  <div class="order-detail">
    <van-nav-bar title="订单详情" left-arrow @click-left="router.back()" />

    <div class="status-banner" :class="statusBannerClass">
      <div class="status-banner__icon">
        <van-icon :name="statusIcon" size="36" />
      </div>
      <div class="status-banner__text">{{ statusText }}</div>
      <div class="status-banner__desc">{{ statusDesc }}</div>
    </div>

    <div class="order-detail__body">
      <div class="address-card glass-card">
        <div class="address-card__icon">
          <van-icon name="location-o" size="20" color="var(--glass-primary)" />
        </div>
        <div class="address-card__content" v-if="addressInfo">
          <div class="address-card__info">
            <span class="address-card__name">{{ addressInfo.name || addressInfo.consignee }}</span>
            <span class="address-card__phone">{{ addressInfo.phone || addressInfo.consigneeTel }}</span>
          </div>
          <div class="address-card__detail">
            {{ addressInfo.province }}{{ addressInfo.city }}{{ addressInfo.district }}{{ addressInfo.address || addressInfo.detailAddress }}
          </div>
        </div>
      </div>

      <div class="items-card glass-card">
        <div class="items-card__title">商品信息</div>
        <div
          v-for="(item, index) in orderItems"
          :key="index"
          class="detail-item"
          @click="goProduct(item.skuId)"
        >
          <img
            :src="resolveImgUrl(item.thumbImg || item.imgUrl)"
            class="detail-item__img"
          />
          <div class="detail-item__info">
            <div class="detail-item__name">{{ item.skuName }}</div>
          </div>
          <div class="detail-item__right">
            <div class="detail-item__price">¥{{ item.skuPrice }}</div>
            <div class="detail-item__num">x{{ item.skuNum }}</div>
          </div>
        </div>
      </div>

      <div class="info-card glass-card">
        <div class="info-card__title">订单信息</div>
        <div class="info-card__row">
          <span class="info-card__label">订单编号</span>
          <span class="info-card__value info-card__value--mono">
            {{ orderInfo.orderNo }}
            <van-icon name="description-o" class="info-card__copy" @click="copyOrderNo" />
          </span>
        </div>
        <div class="info-card__row">
          <span class="info-card__label">下单时间</span>
          <span class="info-card__value">{{ orderInfo.createTime }}</span>
        </div>
        <div class="info-card__row">
          <span class="info-card__label">支付方式</span>
          <span class="info-card__value">{{ orderInfo.payType === 1 ? '支付宝' : '未支付' }}</span>
        </div>
        <div v-if="orderInfo.couponAmount > 0" class="info-card__row">
          <span class="info-card__label">优惠券抵扣</span>
          <span class="info-card__value info-card__discount">-¥{{ Number(orderInfo.couponAmount).toFixed(2) }}</span>
        </div>
        <div v-if="orderInfo.originalTotalAmount && orderInfo.couponAmount > 0" class="info-card__row">
          <span class="info-card__label">商品原价</span>
          <span class="info-card__value info-card__original">¥{{ Number(orderInfo.originalTotalAmount).toFixed(2) }}</span>
        </div>
        <div class="info-card__row info-card__row--last">
          <span class="info-card__label">实付金额</span>
          <span class="info-card__amount">¥{{ payAmount }}</span>
        </div>
      </div>
    </div>

    <div class="action-bar">
      <van-button
        v-if="orderInfo.orderStatus === 0"
        type="primary"
        round
        class="action-bar__btn"
        @click="goPay"
      >
        去付款
      </van-button>
      <van-button
        v-if="orderInfo.orderStatus === 1"
        disabled
        round
        class="action-bar__btn"
      >
        等待发货
      </van-button>
      <van-button
        v-if="orderInfo.orderStatus === 2"
        type="primary"
        round
        class="action-bar__btn"
        @click="handleConfirmReceive"
      >
        确认收货
      </van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { getOrderInfoByOrderNo, mockConfirm } from '../api/order'
import { resolveImgUrl } from '../utils'

const router = useRouter()
const route = useRoute()

const orderInfo = ref<any>({})

const orderItems = computed(() => orderInfo.value.orderItemList || orderInfo.value.orderDetailList || [])
const payAmount = computed(() => (orderInfo.value.totalAmount || orderInfo.value.originalTotalAmount || 0).toFixed(2))
const addressInfo = computed(() => orderInfo.value.userAddress || (orderInfo.value.consignee ? orderInfo.value : null))

const STATUS_MAP: Record<number, { text: string; desc: string; icon: string; banner: string }> = {
  0: { text: '待付款', desc: '请尽快完成支付', icon: 'clock-o', banner: 'banner--pending' },
  1: { text: '待发货', desc: '商家正在准备中', icon: 'logistics', banner: 'banner--processing' },
  2: { text: '已发货', desc: '商品正在配送中', icon: 'truck-o', banner: 'banner--shipped' },
  3: { text: '已完成', desc: '感谢您的购买', icon: 'passed', banner: 'banner--done' },
  [-1]: { text: '已取消', desc: '订单已取消', icon: 'close', banner: 'banner--cancelled' },
}

const statusText = computed(() => STATUS_MAP[orderInfo.value.orderStatus]?.text || '未知')
const statusDesc = computed(() => STATUS_MAP[orderInfo.value.orderStatus]?.desc || '')
const statusIcon = computed(() => STATUS_MAP[orderInfo.value.orderStatus]?.icon || 'question-o')
const statusBannerClass = computed(() => STATUS_MAP[orderInfo.value.orderStatus]?.banner || '')

function copyOrderNo() {
  navigator.clipboard?.writeText(orderInfo.value.orderNo)
  showToast('已复制')
}

function goProduct(skuId: number) {
  router.push(`/product/${skuId}`)
}

function goPay() {
  router.push(`/pay/${orderInfo.value.orderNo}`)
}

async function handleConfirmReceive() {
  try {
    await showConfirmDialog({ title: '确认收货', message: '请确认您已收到商品' })
    await mockConfirm(orderInfo.value.orderNo)
    orderInfo.value.orderStatus = 3
    showToast({ message: '已确认收货', type: 'success' })
  } catch {}
}

async function loadOrder() {
  const orderNo = route.params.orderNo as string
  if (!orderNo) return
  try {
    const res = await getOrderInfoByOrderNo(orderNo)
    orderInfo.value = res
  } catch (e: any) {
    showToast(e.message || '加载失败')
  }
}

onMounted(loadOrder)
</script>

<style scoped>
.order-detail {
  min-height: 100vh;
  background: var(--glass-bg);
  padding-bottom: 80px;
}

.status-banner {
  padding: var(--glass-spacing-xxl) var(--glass-spacing-xl);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--glass-spacing-sm);
  color: #fff;
  position: relative;
  overflow: hidden;
}

.status-banner::before {
  content: '';
  position: absolute;
  inset: 0;
  background: inherit;
  z-index: 0;
}

.status-banner > * {
  position: relative;
  z-index: 1;
}

.banner--pending {
  background: linear-gradient(135deg, #CA8A04, #A16207);
}

.banner--processing {
  background: linear-gradient(135deg, #3B82F6, #1D4ED8);
}

.banner--shipped {
  background: linear-gradient(135deg, #8B5CF6, #6D28D9);
}

.banner--done {
  background: linear-gradient(135deg, #22C55E, #16A34A);
}

.banner--cancelled {
  background: linear-gradient(135deg, #78716C, #57534E);
}

.status-banner__icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

.status-banner__text {
  font-size: var(--glass-font-xxl);
  font-weight: 700;
  font-family: var(--glass-font-family-heading);
  letter-spacing: 1px;
}

.status-banner__desc {
  font-size: var(--glass-font-md);
  opacity: 0.85;
}

.order-detail__body {
  padding: var(--glass-spacing-md);
  display: flex;
  flex-direction: column;
  gap: var(--glass-spacing-md);
  margin-top: calc(-1 * var(--glass-spacing-lg));
  position: relative;
  z-index: 2;
  animation: fadeInUp 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) 0.1s both;
}

.address-card {
  display: flex;
  align-items: flex-start;
  gap: var(--glass-spacing-md);
  padding: var(--glass-spacing-lg);
}

.address-card__icon {
  flex-shrink: 0;
  margin-top: 2px;
}

.address-card__content {
  flex: 1;
  min-width: 0;
}

.address-card__info {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-sm);
  margin-bottom: var(--glass-spacing-xs);
}

.address-card__name {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
}

.address-card__phone {
  font-size: var(--glass-font-md);
  color: var(--glass-text-secondary);
}

.address-card__detail {
  font-size: var(--glass-font-md);
  color: var(--glass-text-secondary);
  line-height: 1.5;
}

.items-card {
  padding: var(--glass-spacing-lg);
}

.items-card__title {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
  margin-bottom: var(--glass-spacing-md);
  font-family: var(--glass-font-family-heading);
}

.detail-item {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-md);
  padding: var(--glass-spacing-sm) 0;
  cursor: pointer;
}

.detail-item + .detail-item {
  border-top: 1px solid rgba(0, 0, 0, 0.04);
}

.detail-item__img {
  width: 64px;
  height: 64px;
  flex-shrink: 0;
  border-radius: var(--glass-radius-sm);
  overflow: hidden;
}

.detail-item__info {
  flex: 1;
  min-width: 0;
}

.detail-item__name {
  font-size: var(--glass-font-md);
  font-weight: 600;
  color: var(--glass-text);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
}

.detail-item__spec {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
  margin-top: 2px;
}

.detail-item__right {
  text-align: right;
  flex-shrink: 0;
}

.detail-item__price {
  font-size: var(--glass-font-md);
  font-weight: 700;
  color: var(--glass-text);
}

.detail-item__num {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
  margin-top: 2px;
}

.info-card {
  padding: var(--glass-spacing-lg);
}

.info-card__title {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
  margin-bottom: var(--glass-spacing-md);
  font-family: var(--glass-font-family-heading);
}

.info-card__row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--glass-spacing-sm) 0;
}

.info-card__row + .info-card__row {
  border-top: 1px solid rgba(0, 0, 0, 0.03);
}

.info-card__row--last {
  padding-top: var(--glass-spacing-md);
}

.info-card__label {
  font-size: var(--glass-font-md);
  color: var(--glass-text-secondary);
  flex-shrink: 0;
}

.info-card__value {
  font-size: var(--glass-font-md);
  color: var(--glass-text);
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-xs);
}

.info-card__value--mono {
  font-family: var(--glass-font-family-heading);
  letter-spacing: 0.3px;
}

.info-card__copy {
  color: var(--glass-text-muted);
  cursor: pointer;
}

.info-card__amount {
  font-size: var(--glass-font-xl);
  font-weight: 700;
  font-family: var(--glass-font-family-heading);
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.info-card__discount {
  color: var(--glass-primary) !important;
  font-weight: 700;
}

.info-card__original {
  color: var(--glass-text-muted) !important;
  text-decoration: line-through;
}

.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  height: 64px;
  padding: 0 var(--glass-spacing-lg);
  padding-bottom: env(safe-area-inset-bottom);
  background: rgba(255, 255, 255, 0.92);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  border-top: 1px solid var(--glass-border);
  box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.06);
  gap: var(--glass-spacing-md);
}

.action-bar__btn {
  min-width: 120px;
  height: 40px;
  font-size: var(--glass-font-md);
  font-weight: 700;
}
</style>
