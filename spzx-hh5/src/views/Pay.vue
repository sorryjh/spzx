<template>
  <div class="pay-page">
    <van-nav-bar title="收银台" left-arrow @click-left="router.back()" />

    <div class="pay-page__body">
      <div class="amount-card">
        <div class="amount-card__label">支付金额</div>
        <div class="amount-card__value">
          <span class="amount-card__symbol">¥</span>
          <span class="amount-card__num">{{ integerPart }}</span>
          <span class="amount-card__decimal">.{{ decimalPart }}</span>
        </div>
        <div class="amount-card__order">订单号：{{ orderInfo.orderNo }}</div>
        <div v-if="orderInfo.couponAmount > 0" class="amount-card__discount">
          <span>已优惠 ¥{{ Number(orderInfo.couponAmount).toFixed(2) }}</span>
          <span v-if="orderInfo.originalTotalAmount" class="amount-card__original">原价 ¥{{ Number(orderInfo.originalTotalAmount).toFixed(2) }}</span>
        </div>
      </div>

      <div class="pay-methods glass-card">
        <div class="pay-methods__title">支付方式</div>

        <div
          class="pay-method pay-method--active"
          @click="selectedMethod = 'alipay'"
        >
          <div class="pay-method__icon pay-method__icon--alipay">
            <van-icon name="alipay" size="24" />
          </div>
          <div class="pay-method__info">
            <div class="pay-method__name">支付宝</div>
            <div class="pay-method__desc">推荐使用支付宝支付</div>
          </div>
          <div class="pay-method__radio" :class="{ 'pay-method__radio--checked': selectedMethod === 'alipay' }">
            <div v-if="selectedMethod === 'alipay'" class="pay-method__radio-dot" />
          </div>
        </div>

        <div
          class="pay-method pay-method--active"
          @click="selectedMethod = 'wechat'"
        >
          <div class="pay-method__icon pay-method__icon--wechat">
            <van-icon name="wechat" size="24" />
          </div>
          <div class="pay-method__info">
            <div class="pay-method__name">微信支付</div>
            <div class="pay-method__desc">推荐使用微信支付</div>
          </div>
          <div class="pay-method__radio" :class="{ 'pay-method__radio--checked': selectedMethod === 'wechat' }">
            <div v-if="selectedMethod === 'wechat'" class="pay-method__radio-dot" />
          </div>
        </div>
      </div>
    </div>

    <div class="pay-page__footer">
      <van-button
        v-if="!paid"
        type="primary"
        round
        block
        class="pay-btn"
        :loading="paying"
        loading-text="支付中..."
        @click="handlePay"
      >
        确认支付
      </van-button>
    </div>

    <transition name="fade">
      <div v-if="paid" class="pay-success-overlay">
        <div class="pay-success-card glass-card">
          <van-icon name="checked" size="64" color="#22C55E" />
          <h2 class="pay-success-title">支付成功</h2>
          <p class="pay-success-no">订单号：{{ orderInfo.orderNo }}</p>
          <p class="pay-success-amount">¥{{ payAmount.toFixed(2) }}</p>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { getOrderInfoByOrderNo, updateOrderStatus } from '../api/order'

const router = useRouter()
const route = useRoute()

const orderInfo = ref<any>({
  orderNo: '',
  totalAmount: 0,
  originalTotalAmount: 0,
  orderStatus: 0,
})
const selectedMethod = ref('wechat')
const paying = ref(false)
const paid = ref(false)

const payAmount = computed(() => orderInfo.value.totalAmount || orderInfo.value.originalTotalAmount || 0)
const integerPart = computed(() => Math.floor(payAmount.value))
const decimalPart = computed(() => (payAmount.value % 1).toFixed(2).substring(2))

async function loadOrder() {
  const orderNo = route.params.orderNo as string
  if (!orderNo) return
  try {
    const res = await getOrderInfoByOrderNo(orderNo)
    if (res) {
      orderInfo.value = res
    }
  } catch (e: any) {
    showToast(e.message || '加载失败')
  }
}

async function handlePay() {
  if (!orderInfo.value.orderNo) return
  paying.value = true
  try {
    await updateOrderStatus(orderInfo.value.orderNo, 1)
    paid.value = true
    const methodName = selectedMethod.value === 'wechat' ? '微信' : '支付宝'
    showToast({ message: `${methodName}支付成功`, type: 'success' })
    setTimeout(() => {
      router.replace('/order/list?status=1')
    }, 1500)
  } catch (e: any) {
    showToast(e.message || '支付失败')
  } finally {
    paying.value = false
  }
}

onMounted(loadOrder)
</script>

<style scoped>
.pay-page {
  min-height: 100vh;
  background: var(--glass-bg);
  padding-bottom: 100px;
}

.pay-page__body {
  padding: var(--glass-spacing-md);
  display: flex;
  flex-direction: column;
  gap: var(--glass-spacing-md);
  animation: fadeInUp 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.amount-card {
  background: linear-gradient(135deg, #1C1917, #292524);
  border-radius: var(--glass-radius-lg);
  padding: var(--glass-spacing-xxl) var(--glass-spacing-xl);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--glass-spacing-md);
  position: relative;
  overflow: hidden;
  box-shadow: var(--glass-shadow-xl);
}

.amount-card::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -30%;
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(202, 138, 4, 0.15), transparent 70%);
  animation: glassPulse 4s ease-in-out infinite;
}

.amount-card::after {
  content: '';
  position: absolute;
  bottom: -40%;
  left: -20%;
  width: 160px;
  height: 160px;
  background: radial-gradient(circle, rgba(234, 179, 8, 0.1), transparent 70%);
  animation: glassPulse 5s ease-in-out infinite 1s;
}

.amount-card__label {
  font-size: var(--glass-font-md);
  color: rgba(255, 255, 255, 0.6);
  position: relative;
  z-index: 1;
}

.amount-card__value {
  display: flex;
  align-items: baseline;
  color: var(--glass-text-white);
  position: relative;
  z-index: 1;
}

.amount-card__symbol {
  font-size: var(--glass-font-xl);
  font-weight: 700;
  margin-right: 4px;
}

.amount-card__num {
  font-size: 48px;
  font-weight: 700;
  font-family: var(--glass-font-family-heading);
  line-height: 1;
  background: linear-gradient(135deg, #EAB308, #FCD34D);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.amount-card__decimal {
  font-size: var(--glass-font-xxl);
  font-weight: 700;
  font-family: var(--glass-font-family-heading);
  background: linear-gradient(135deg, #EAB308, #FCD34D);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.amount-card__order {
  font-size: var(--glass-font-sm);
  color: rgba(255, 255, 255, 0.4);
  font-family: var(--glass-font-family-heading);
  letter-spacing: 0.5px;
  position: relative;
  z-index: 1;
}

.amount-card__discount {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-sm);
  font-size: var(--glass-font-sm);
  color: #FDE68A;
  position: relative;
  z-index: 1;
  background: rgba(202, 138, 4, 0.15);
  padding: 4px 12px;
  border-radius: var(--glass-radius-round);
}

.amount-card__original {
  color: rgba(255, 255, 255, 0.35);
  text-decoration: line-through;
}

.pay-methods {
  padding: var(--glass-spacing-lg);
}

.pay-methods__title {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
  margin-bottom: var(--glass-spacing-lg);
  font-family: var(--glass-font-family-heading);
}

.pay-method {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-md);
  padding: var(--glass-spacing-lg);
  border-radius: var(--glass-radius-md);
  transition: all var(--glass-transition-fast);
  cursor: pointer;
}

.pay-method + .pay-method {
  margin-top: var(--glass-spacing-sm);
}

.pay-method--active:active {
  background: rgba(0, 0, 0, 0.02);
}

.pay-method--disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pay-method__icon {
  width: 44px;
  height: 44px;
  border-radius: var(--glass-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.pay-method__icon--alipay {
  background: linear-gradient(135deg, #1677FF, #0958D9);
  color: #fff;
}

.pay-method__icon--wechat {
  background: linear-gradient(135deg, #07C160, #059A4A);
  color: #fff;
}

.pay-method__info {
  flex: 1;
}

.pay-method__name {
  font-size: var(--glass-font-lg);
  font-weight: 600;
  color: var(--glass-text);
}

.pay-method__desc {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
  margin-top: 2px;
}

.pay-method__radio {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  border: 2px solid rgba(0, 0, 0, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all var(--glass-transition-fast);
}

.pay-method__radio--checked {
  border-color: var(--glass-primary);
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  box-shadow: 0 2px 8px rgba(202, 138, 4, 0.3);
}

.pay-method__radio-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #fff;
}

.pay-method__radio--disabled {
  border-color: rgba(0, 0, 0, 0.06);
}

.pay-page__footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  padding: var(--glass-spacing-md) var(--glass-spacing-xl);
  padding-bottom: calc(var(--glass-spacing-md) + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.92);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  border-top: 1px solid var(--glass-border);
  box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.06);
}

.pay-btn {
  height: 48px;
  font-size: var(--glass-font-lg);
  font-weight: 700;
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark)) !important;
  border-color: transparent !important;
  box-shadow: var(--glass-shadow-gold) !important;
}

.pay-success-overlay {
  position: fixed;
  inset: 0;
  z-index: 200;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.pay-success-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 40px 32px;
  margin: 0 32px;
  animation: scaleIn 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.pay-success-title {
  font-family: var(--glass-font-family-heading);
  font-size: 22px;
  font-weight: 700;
  color: #22C55E;
}

.pay-success-no {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
}

.pay-success-amount {
  font-size: 28px;
  font-weight: 700;
  font-family: var(--glass-font-family-heading);
  color: var(--glass-text);
  margin-top: 8px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
