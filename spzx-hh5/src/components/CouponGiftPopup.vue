<template>
  <van-popup
    :show="visible"
    position="center"
    :overlay="true"
    :close-on-click-overlay="false"
    round
    class="gift-popup"
    @update:show="onClose"
  >
    <div class="gift-popup__content">
      <div class="gift-popup__header">
        <div class="gift-popup__gift-icon">
          <van-icon name="gift-o" size="48" color="#CA8A04" />
        </div>
        <h2 class="gift-popup__title">新用户注册大礼包</h2>
        <p class="gift-popup__subtitle">恭喜获得专属优惠券，快去选购吧</p>
      </div>

      <div class="gift-popup__coupon-list">
        <div
          v-for="(coupon, idx) in coupons"
          :key="coupon.id"
          class="gift-coupon"
          :style="{ animationDelay: `${idx * 100 + 200}ms` }"
        >
          <div class="gift-coupon__left">
            <div v-if="coupon.couponType === 1" class="gift-coupon__amount">
              <span class="gift-coupon__symbol">¥</span>
              <span class="gift-coupon__value">{{ coupon.amount }}</span>
            </div>
            <div v-else class="gift-coupon__amount">
              <span class="gift-coupon__value">{{ coupon.discount }}</span>
              <span class="gift-coupon__symbol">折</span>
            </div>
            <p class="gift-coupon__condition">
              {{ coupon.minAmount > 0 ? `满${coupon.minAmount}可用` : '无门槛' }}
            </p>
          </div>
          <div class="gift-coupon__divider"></div>
          <div class="gift-coupon__right">
            <h3 class="gift-coupon__name">{{ coupon.couponName }}</h3>
            <p class="gift-coupon__type-tag">
              {{ coupon.couponType === 1 ? '满减券' : '折扣券' }}
            </p>
          </div>
          <div v-if="claimed" class="gift-coupon__check">
            <van-icon name="success" size="20" color="#fff" />
          </div>
        </div>
      </div>

      <button
        class="gift-popup__btn"
        :class="{ 'gift-popup__btn--loading': claiming }"
        :disabled="claiming"
        @click="onClaim"
      >
        <van-loading v-if="claiming" size="20" color="#fff" />
        <span v-else>{{ claimed ? '已领取，去使用' : '一键领取' }}</span>
      </button>

      <p v-if="claimed" class="gift-popup__tip">优惠券已放入您的账户</p>

      <div class="gift-popup__close" @click="onClose">
        <van-icon name="cross" size="20" color="rgba(255,255,255,0.6)" />
      </div>
    </div>
  </van-popup>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getNewUserCouponTemplates, claimNewUserCoupons } from '../api/coupon'

const props = defineProps<{
  visible: boolean
}>()

const emit = defineEmits<{
  (e: 'update:visible', val: boolean): void
  (e: 'claimed'): void
}>()

const router = useRouter()
const claiming = ref(false)
const claimed = ref(false)
const coupons = ref<any[]>([])

watch(() => props.visible, async (val) => {
  if (val && coupons.value.length === 0) {
    try {
      const res = await getNewUserCouponTemplates()
      coupons.value = Array.isArray(res) ? res : []
    } catch {
      coupons.value = []
    }
  }
})

function onClaim() {
  if (claimed.value) {
    emit('update:visible', false)
    router.push('/coupon')
  } else {
    claimCoupons()
  }
}

async function claimCoupons() {
  claiming.value = true
  try {
    const res = await claimNewUserCoupons()
    if (Array.isArray(res) && res.length > 0) {
      coupons.value = res
    }
    claimed.value = true
    showToast({ message: '领取成功！', type: 'success' })
    emit('claimed')
  } catch (err: any) {
    showToast(err?.message || '领取失败')
  } finally {
    claiming.value = false
  }
}

function onClose() {
  emit('update:visible', false)
}
</script>

<style scoped>
.gift-popup {
  background: transparent !important;
  width: 88vw !important;
  max-width: 360px;
}

.gift-popup__content {
  position: relative;
  background: linear-gradient(160deg, #1C1917 0%, #292524 50%, #1C1917 100%);
  border-radius: var(--glass-radius-xl);
  padding: 28px 20px 24px;
  overflow: hidden;
}

.gift-popup__content::before {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at top center, rgba(202, 138, 4, 0.2), transparent 60%);
  pointer-events: none;
}

.gift-popup__header {
  position: relative;
  text-align: center;
  margin-bottom: 20px;
}

.gift-popup__gift-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 12px;
  background: rgba(202, 138, 4, 0.12);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: giftBounce 2s ease-in-out infinite;
  box-shadow: 0 0 30px rgba(202, 138, 4, 0.2);
}

.gift-popup__title {
  font-family: var(--glass-font-family-heading);
  font-size: var(--glass-font-xxl);
  font-weight: 700;
  color: #FDE68A;
  letter-spacing: 2px;
  margin-bottom: 6px;
}

.gift-popup__subtitle {
  font-size: var(--glass-font-sm);
  color: rgba(255, 255, 255, 0.5);
}

.gift-popup__coupon-list {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 20px;
}

.gift-coupon {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(202, 138, 4, 0.15);
  border-radius: var(--glass-radius-md);
  overflow: hidden;
  animation: couponSlideIn 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
  position: relative;
}

.gift-coupon__left {
  flex-shrink: 0;
  width: 90px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  padding: 12px 8px;
  background: linear-gradient(135deg, rgba(202, 138, 4, 0.15), rgba(202, 138, 4, 0.05));
}

.gift-coupon__amount {
  display: flex;
  align-items: baseline;
  color: #FDE68A;
}

.gift-coupon__symbol {
  font-size: var(--glass-font-sm);
  font-weight: 700;
}

.gift-coupon__value {
  font-size: 24px;
  font-weight: 700;
  font-family: var(--glass-font-family-heading);
  line-height: 1;
}

.gift-coupon__condition {
  font-size: 10px;
  color: rgba(253, 230, 138, 0.6);
}

.gift-coupon__divider {
  width: 1px;
  align-self: stretch;
  background: repeating-linear-gradient(
    to bottom,
    transparent,
    transparent 3px,
    rgba(202, 138, 4, 0.2) 3px,
    rgba(202, 138, 4, 0.2) 6px
  );
}

.gift-coupon__right {
  flex: 1;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.gift-coupon__name {
  font-size: var(--glass-font-md);
  font-weight: 600;
  color: rgba(255, 255, 255, 0.9);
}

.gift-coupon__type-tag {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.4);
  background: rgba(255, 255, 255, 0.06);
  padding: 2px 8px;
  border-radius: var(--glass-radius-round);
  display: inline-block;
  width: fit-content;
}

.gift-coupon__check {
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #CA8A04, #A16207);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(202, 138, 4, 0.3);
}

.gift-popup__btn {
  position: relative;
  width: 100%;
  height: 48px;
  border: none;
  border-radius: var(--glass-radius-round);
  background: linear-gradient(135deg, #CA8A04, #A16207);
  color: #fff;
  font-size: var(--glass-font-lg);
  font-weight: 700;
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(202, 138, 4, 0.3);
  transition: all var(--glass-transition-spring);
  display: flex;
  align-items: center;
  justify-content: center;
  letter-spacing: 4px;
  overflow: hidden;
}

.gift-popup__btn::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.25), transparent);
  animation: shimmerSlide 2s ease-in-out infinite;
}

.gift-popup__btn:active:not(:disabled) {
  transform: scale(0.96);
}

.gift-popup__btn:disabled {
  opacity: 0.8;
  cursor: not-allowed;
}

.gift-popup__btn--loading::after {
  display: none;
}

.gift-popup__tip {
  text-align: center;
  font-size: var(--glass-font-xs);
  color: rgba(255, 255, 255, 0.4);
  margin-top: 10px;
}

.gift-popup__close {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
  transition: background var(--glass-transition-fast);
  z-index: 10;
}

.gift-popup__close:active {
  background: rgba(255, 255, 255, 0.15);
}

@keyframes giftBounce {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-8px) scale(1.05); }
}

@keyframes couponSlideIn {
  from {
    opacity: 0;
    transform: translateX(-20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateX(0) scale(1);
  }
}

@keyframes shimmerSlide {
  0% { left: -100%; }
  100% { left: 100%; }
}
</style>
