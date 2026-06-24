<template>
  <div class="order-confirm">
    <van-nav-bar title="确认订单" left-arrow @click-left="router.back()" />

    <div v-if="loading" class="loading-wrap">
      <van-loading size="36" color="var(--glass-primary)" />
    </div>

    <template v-else>
      <div class="order-confirm__body">
        <div class="address-card glass-card" @click="goSelectAddress">
        <div v-if="selectedAddress" class="address-card__content">
          <div class="address-card__info">
            <span class="address-card__name">{{ selectedAddress.name }}</span>
            <span class="address-card__phone">{{ selectedAddress.phone }}</span>
            <van-tag v-if="selectedAddress.isDefault" type="primary" class="address-card__tag">默认</van-tag>
          </div>
          <div class="address-card__detail">
            {{ selectedAddress.province }}{{ selectedAddress.city }}{{ selectedAddress.district }} {{ selectedAddress.detailAddress }}
          </div>
        </div>
        <div v-else class="address-card__empty">
          <van-icon name="add-o" size="20" />
          <span>请添加收货地址</span>
        </div>
        <van-icon name="arrow" color="var(--glass-text-muted)" />
      </div>

      <div class="order-items glass-card">
        <div class="order-items__title">商品清单</div>
        <div
          v-for="(item, index) in orderItems"
          :key="index"
          class="order-item"
        >
          <img
            :src="resolveImgUrl(item.thumbImg)"
            class="order-item__img"
          />
          <div class="order-item__info">
            <div class="order-item__name">{{ item.skuName }}</div>
          </div>
          <div class="order-item__right">
            <div class="order-item__price">¥{{ item.skuPrice }}</div>
            <div class="order-item__num">x{{ item.skuNum }}</div>
          </div>
        </div>
      </div>

      <div class="pay-info glass-card">
        <div class="pay-info__row">
          <span>商品金额</span>
          <span class="pay-info__value">¥{{ totalAmount.toFixed(2) }}</span>
        </div>
        <div class="pay-info__row" @click="showCouponSheet = true" style="cursor: pointer;">
          <span>优惠券</span>
          <span v-if="selectedCoupon" class="pay-info__value pay-info__coupon">-¥{{ couponDiscount.toFixed(2) }}</span>
          <span v-else-if="usableCoupons.length" class="pay-info__value pay-info__coupon-hint">{{ usableCoupons.length }}张可用 <van-icon name="arrow" /></span>
          <span v-else class="pay-info__value pay-info__no-coupon">暂无可用</span>
        </div>
        <div class="pay-info__row">
          <span>运费</span>
          <span class="pay-info__value pay-info__freight">¥0.00</span>
        </div>
        <div class="pay-info__divider" />
        <div class="pay-info__row pay-info__row--total">
          <span>应付金额</span>
          <span class="pay-info__amount">¥{{ payAmount.toFixed(2) }}</span>
        </div>
      </div>

      <div class="remark-card glass-card">
        <div class="remark-card__title">订单备注</div>
        <van-field
          v-model="remark"
          type="textarea"
          placeholder="选填：有什么需要备注的吗？"
          :maxlength="200"
          show-word-limit
          class="remark-card__input"
        />
      </div>
    </div>

    <div class="bottom-bar" v-if="!loading">
      <div class="bottom-bar__info">
        <span class="bottom-bar__label">应付：</span>
        <span class="bottom-bar__price">¥{{ payAmount.toFixed(2) }}</span>
      </div>
      <van-button
        type="primary"
        class="bottom-bar__btn"
        :loading="submitting"
        loading-text="提交中..."
        @click="handleSubmit"
      >
        提交订单
      </van-button>
    </div>

    <van-action-sheet
      v-model:show="showCouponSheet"
      title="选择优惠券"
      :close-on-click-action="true"
    >
      <div class="coupon-sheet">
        <div
          class="coupon-sheet__item"
          :class="{ 'coupon-sheet__item--active': !selectedCoupon }"
          @click="selectCoupon(null)"
        >
          <span class="coupon-sheet__name">不使用优惠券</span>
          <van-icon v-if="!selectedCoupon" name="success" color="var(--glass-primary)" size="18" />
        </div>
        <div
          v-for="coupon in usableCoupons"
          :key="coupon.id"
          class="coupon-sheet__item"
          :class="{ 'coupon-sheet__item--active': selectedCoupon?.id === coupon.id }"
          @click="selectCoupon(coupon)"
        >
          <div class="coupon-sheet__left">
            <div class="coupon-sheet__amount">
              <template v-if="coupon.couponType === 1">
                <span class="coupon-sheet__symbol">¥</span>{{ coupon.amount }}
              </template>
              <template v-else>
                {{ coupon.discount }}折
              </template>
            </div>
            <div class="coupon-sheet__condition">
              {{ coupon.minAmount > 0 ? `满${coupon.minAmount}可用` : '无门槛' }}
            </div>
          </div>
          <div class="coupon-sheet__right">
            <div class="coupon-sheet__name">{{ coupon.couponName }}</div>
            <div class="coupon-sheet__type">{{ coupon.couponType === 1 ? '满减券' : '折扣券' }}</div>
          </div>
          <van-icon v-if="selectedCoupon?.id === coupon.id" name="success" color="var(--glass-primary)" size="18" />
        </div>
      </div>
    </van-action-sheet>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onActivated } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getTrade, submitOrder } from '../api/order'
import { getAddressList } from '../api/address'
import { useTradeStore } from '../store/trade'
import { resolveImgUrl } from '../utils'

const router = useRouter()
const tradeStore = useTradeStore()

const loading = ref(true)
const submitting = ref(false)
const tradeData = ref<any>(null)
const addressList = ref<any[]>([])
const selectedAddressId = ref<number | null>(null)
const remark = ref('')
const showCouponSheet = ref(false)
const selectedCoupon = ref<any>(null)

const orderItems = computed(() => tradeData.value?.orderItemList || [])
const totalAmount = computed(() => Number(tradeData.value?.totalAmount) || 0)
const usableCoupons = computed(() => tradeData.value?.usableCouponList || [])

const couponDiscount = computed(() => {
  if (!selectedCoupon.value) return 0
  const coupon = selectedCoupon.value
  if (coupon.couponType === 1) {
    return Number(coupon.amount) || 0
  }
  if (coupon.couponType === 2) {
    const discount = Number(coupon.discount) || 1
    return Math.round(totalAmount.value * (1 - discount) * 100) / 100
  }
  return 0
})

const payAmount = computed(() => {
  const pay = totalAmount.value - couponDiscount.value
  return pay > 0 ? pay : 0
})

const selectedAddress = computed(() => {
  if (selectedAddressId.value) {
    return addressList.value.find(a => a.id === selectedAddressId.value)
  }
  return addressList.value.find(a => a.isDefault === 1) || addressList.value[0] || null
})

function selectCoupon(coupon: any) {
  selectedCoupon.value = coupon
  showCouponSheet.value = false
}

function goSelectAddress() {
  router.push('/address?select=1')
}

function selectAddressFromQuery() {
  const saved = sessionStorage.getItem('selectedAddress')
  if (saved) {
    const addr = JSON.parse(saved)
    selectedAddressId.value = addr.id
    sessionStorage.removeItem('selectedAddress')
  }
}

const fetchData = async () => {
  loading.value = true
  selectedCoupon.value = null
  try {
    const addresses = await getAddressList().catch(() => [])
    addressList.value = addresses || []

    if (tradeStore.buyNowTrade) {
      tradeData.value = tradeStore.buyNowTrade
    } else {
      const trade = await getTrade()
      tradeData.value = trade
    }
  } catch {
    showToast({ message: '加载失败', type: 'fail' })
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!selectedAddress.value) {
    showToast('请添加收货地址')
    return
  }
  submitting.value = true
  try {
    const addr = selectedAddress.value
    const data: any = {
      userAddressId: addr.id,
      feightFee: 0,
      consignee: addr.name,
      consigneeTel: addr.phone,
      deliveryAddress: `${addr.province || ''}${addr.city || ''}${addr.district || ''} ${addr.detailAddress || ''}`.trim(),
      orderItemList: orderItems.value.map((item: any) => ({
        skuId: item.skuId,
        skuName: item.skuName,
        thumbImg: item.thumbImg,
        skuPrice: item.skuPrice,
        skuNum: item.skuNum
      })),
      remark: remark.value || undefined
    }
    if (selectedCoupon.value) {
      data.couponId = selectedCoupon.value.id
    }
    const res = await submitOrder(data)
    tradeStore.clearTrade()
    showToast({ message: '下单成功', type: 'success' })
    const orderNo = res?.orderNo
    if (!orderNo) {
      showToast({ message: '获取订单号失败', type: 'fail' })
      return
    }
    router.replace(`/pay/${orderNo}`)
  } catch (e: any) {
    showToast({ message: e?.message || '下单失败', type: 'fail' })
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  selectAddressFromQuery()
  fetchData()
})
onActivated(fetchData)
</script>

<style scoped>
.order-confirm {
  min-height: 100vh;
  background: var(--glass-bg);
  padding-bottom: 80px;
}

.loading-wrap {
  display: flex;
  justify-content: center;
  padding: 80px 0;
}

.order-confirm__body {
  padding: var(--glass-spacing-md);
  display: flex;
  flex-direction: column;
  gap: var(--glass-spacing-md);
  animation: fadeInUp 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.address-card {
  display: flex;
  align-items: center;
  padding: var(--glass-spacing-lg);
  cursor: pointer;
  transition: all var(--glass-transition-fast);
}

.address-card:active {
  transform: scale(0.98);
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

.address-card__tag {
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  color: #fff;
  border: none;
}

.address-card__detail {
  font-size: var(--glass-font-md);
  color: var(--glass-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.address-card__empty {
  flex: 1;
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-sm);
  color: var(--glass-text-muted);
  font-size: var(--glass-font-md);
}

.order-items {
  padding: var(--glass-spacing-lg);
}

.order-items__title {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
  margin-bottom: var(--glass-spacing-md);
  font-family: var(--glass-font-family-heading);
}

.order-item {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-md);
  padding: var(--glass-spacing-md) 0;
}

.order-item + .order-item {
  border-top: 1px solid rgba(0, 0, 0, 0.04);
}

.order-item__img {
  width: 72px;
  height: 72px;
  flex-shrink: 0;
  border-radius: var(--glass-radius-sm);
  overflow: hidden;
}

.order-item__info {
  flex: 1;
  min-width: 0;
}

.order-item__name {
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

.order-item__spec {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
  margin-top: var(--glass-spacing-xs);
}

.order-item__right {
  text-align: right;
  flex-shrink: 0;
}

.order-item__price {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-primary-dark);
}

.order-item__num {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
  margin-top: var(--glass-spacing-xs);
}

.pay-info {
  padding: var(--glass-spacing-lg);
}

.pay-info__row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--glass-spacing-sm) 0;
  font-size: var(--glass-font-md);
  color: var(--glass-text-secondary);
}

.pay-info__value {
  color: var(--glass-text);
  font-weight: 600;
}

.pay-info__freight {
  color: var(--glass-text);
}

.pay-info__divider {
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(202, 138, 4, 0.2), transparent);
  margin: var(--glass-spacing-sm) 0;
}

.pay-info__row--total {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
}

.pay-info__amount {
  font-size: var(--glass-font-xl);
  font-weight: 700;
  font-family: var(--glass-font-family-heading);
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.remark-card {
  padding: var(--glass-spacing-lg);
}

.remark-card__title {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
  margin-bottom: var(--glass-spacing-sm);
  font-family: var(--glass-font-family-heading);
}

.remark-card__input {
  background: var(--glass-bg-elevated);
  border-radius: var(--glass-radius-md);
  padding: var(--glass-spacing-sm);
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  padding: 0 var(--glass-spacing-lg);
  padding-bottom: env(safe-area-inset-bottom);
  background: rgba(255, 255, 255, 0.92);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  border-top: 1px solid var(--glass-border);
  box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.06);
}

.bottom-bar__info {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.bottom-bar__label {
  font-size: var(--glass-font-md);
  color: var(--glass-text-secondary);
}

.bottom-bar__price {
  font-size: var(--glass-font-xxl);
  font-weight: 700;
  font-family: var(--glass-font-family-heading);
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.bottom-bar__btn {
  min-width: 140px;
  height: 44px;
  font-size: var(--glass-font-lg);
}

.pay-info__coupon {
  color: var(--glass-primary);
  font-weight: 700;
}

.pay-info__coupon-hint {
  color: var(--glass-primary);
  font-size: var(--glass-font-sm);
  display: flex;
  align-items: center;
  gap: 2px;
}

.pay-info__no-coupon {
  color: var(--glass-text-muted);
  font-weight: 400;
}

.coupon-sheet {
  padding: var(--glass-spacing-md);
  max-height: 50vh;
  overflow-y: auto;
}

.coupon-sheet__item {
  display: flex;
  align-items: center;
  padding: var(--glass-spacing-md);
  margin-bottom: var(--glass-spacing-sm);
  border-radius: var(--glass-radius-md);
  border: 1px solid var(--glass-border);
  cursor: pointer;
  transition: all var(--glass-transition-fast);
}

.coupon-sheet__item:active {
  transform: scale(0.98);
}

.coupon-sheet__item--active {
  border-color: var(--glass-primary);
  background: rgba(202, 138, 4, 0.05);
}

.coupon-sheet__left {
  flex-shrink: 0;
  width: 80px;
  text-align: center;
  padding-right: var(--glass-spacing-md);
  border-right: 1px dashed var(--glass-border);
}

.coupon-sheet__amount {
  font-size: 20px;
  font-weight: 700;
  color: var(--glass-primary-dark);
  font-family: var(--glass-font-family-heading);
}

.coupon-sheet__symbol {
  font-size: var(--glass-font-sm);
}

.coupon-sheet__condition {
  font-size: 10px;
  color: var(--glass-text-muted);
  margin-top: 2px;
}

.coupon-sheet__right {
  flex: 1;
  padding-left: var(--glass-spacing-md);
  min-width: 0;
}

.coupon-sheet__name {
  font-size: var(--glass-font-md);
  font-weight: 600;
  color: var(--glass-text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.coupon-sheet__type {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
  margin-top: 2px;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
