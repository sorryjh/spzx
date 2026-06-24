<template>
  <div
    class="cart-item glass-card"
    :class="{ 'cart-item--checked': item.isChecked === 1 }"
  >
    <div class="cart-item__check" @click.stop="$emit('check', item.skuId, item.isChecked !== 1)">
      <div class="check-circle" :class="{ 'check-circle--active': item.isChecked === 1 }">
        <van-icon v-if="item.isChecked === 1" name="success" size="12" color="#fff" />
      </div>
    </div>

    <div class="cart-item__img" @click="$router.push(`/product/${item.skuId}`)">
      <img :src="resolveImgUrl(item.imgUrl)" :alt="item.skuName" />
    </div>

    <div class="cart-item__info">
      <div class="cart-item__name">{{ item.skuName }}</div>
      <div class="cart-item__bottom">
        <div class="cart-item__price">
          <span class="price-symbol">¥</span>
          <span class="price-value">{{ item.cartPrice || item.skuPrice || 0 }}</span>
        </div>
        <div class="cart-item__stepper">
          <button
            class="stepper-btn"
            :disabled="item.skuNum <= 1"
            @click="$emit('changeNum', item.skuId, item.skuNum - 1)"
          >
            <van-icon name="minus" size="12" />
          </button>
          <span class="stepper-num">{{ item.skuNum }}</span>
          <button
            class="stepper-btn stepper-btn--plus"
            @click="$emit('changeNum', item.skuId, item.skuNum + 1)"
          >
            <van-icon name="plus" size="12" />
          </button>
        </div>
      </div>
    </div>

    <div class="cart-item__delete" @click="$emit('delete', item.skuId)">
      <van-icon name="delete-o" size="18" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { resolveImgUrl } from '../utils'

interface CartInfo {
  skuId: number | string
  imgUrl?: string
  skuName: string
  cartPrice?: number
  skuPrice?: number
  skuNum: number
  isChecked: number
}

defineProps<{
  item: CartInfo
}>()

defineEmits<{
  check: [skuId: number | string, checked: boolean]
  changeNum: [skuId: number | string, num: number]
  delete: [skuId: number | string]
}>()
</script>

<style scoped>
.cart-item {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-md);
  padding: var(--glass-spacing-lg);
  margin-bottom: var(--glass-spacing-md);
  transition: all var(--glass-transition-normal);
  animation: fadeInUp 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.cart-item--checked {
  border-color: rgba(202, 138, 4, 0.25);
  box-shadow: var(--glass-shadow-md), 0 0 0 1px rgba(202, 138, 4, 0.1);
}

.cart-item__check {
  flex-shrink: 0;
  padding: var(--glass-spacing-xs);
  cursor: pointer;
}

.check-circle {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  border: 2px solid var(--glass-text-muted);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--glass-transition-spring);
}

.check-circle--active {
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  border-color: transparent;
  box-shadow: 0 2px 8px rgba(202, 138, 4, 0.3);
  transform: scale(1.05);
}

.cart-item__img {
  flex-shrink: 0;
  width: 88px;
  height: 88px;
  border-radius: var(--glass-radius-md);
  overflow: hidden;
  background: var(--glass-bg-elevated);
}

.cart-item__img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--glass-transition-normal);
}

.cart-item__img:active img {
  transform: scale(1.05);
}

.cart-item__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: var(--glass-spacing-sm);
  height: 88px;
}

.cart-item__name {
  font-size: var(--glass-font-md);
  font-weight: 500;
  color: var(--glass-text);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.cart-item__bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.cart-item__price {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.price-symbol {
  font-size: var(--glass-font-sm);
  font-weight: 700;
  color: var(--glass-primary);
}

.price-value {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-primary);
  font-family: var(--glass-font-family-heading);
}

.cart-item__stepper {
  display: flex;
  align-items: center;
  gap: 2px;
  background: var(--glass-bg-elevated);
  border-radius: var(--glass-radius-round);
  border: 1px solid var(--glass-border-subtle);
  padding: 2px;
}

.stepper-btn {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--glass-bg-card);
  color: var(--glass-text-secondary);
  transition: all var(--glass-transition-fast);
  border: none;
  cursor: pointer;
}

.stepper-btn:active {
  transform: scale(0.9);
  background: rgba(202, 138, 4, 0.1);
  color: var(--glass-primary);
}

.stepper-btn:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

.stepper-btn--plus {
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  color: #fff;
  box-shadow: 0 2px 6px rgba(202, 138, 4, 0.25);
}

.stepper-btn--plus:active {
  background: linear-gradient(135deg, var(--glass-primary-dark), var(--glass-primary));
  color: #fff;
}

.stepper-num {
  min-width: 32px;
  text-align: center;
  font-size: var(--glass-font-md);
  font-weight: 600;
  color: var(--glass-text);
  font-family: var(--glass-font-family-heading);
}

.cart-item__delete {
  flex-shrink: 0;
  padding: var(--glass-spacing-sm);
  color: var(--glass-text-muted);
  cursor: pointer;
  transition: all var(--glass-transition-fast);
  align-self: flex-start;
}

.cart-item__delete:active {
  color: #EF4444;
  transform: scale(0.9);
}
</style>
