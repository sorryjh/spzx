<template>
  <div class="product-card glass-card" @click="goDetail">
    <div class="product-card__img">
      <img :src="resolveImgUrl(product.thumbImg)" :alt="product.skuName" loading="lazy" />
      <div class="product-card__shimmer"></div>
    </div>
    <div class="product-card__info">
      <div class="product-card__name">{{ product.skuName }}</div>
      <div class="product-card__price-row">
        <span class="product-card__price">
          <span class="price-symbol">¥</span>{{ product.salePrice }}
        </span>
        <span v-if="product.marketPrice && product.marketPrice > product.salePrice" class="product-card__market">
          ¥{{ product.marketPrice }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { resolveImgUrl } from '../utils'

interface Product {
  id?: number | string
  skuId?: number | string
  thumbImg?: string
  skuName: string
  salePrice: number
  marketPrice?: number
}

const props = defineProps<{
  product: Product
}>()

const router = useRouter()

function goDetail() {
  const id = props.product.id ?? props.product.skuId
  if (id) {
    router.push(`/product/${id}`)
  }
}
</script>

<style scoped>
.product-card {
  overflow: hidden;
  cursor: pointer;
  transition: all var(--glass-transition-spring);
  animation: cardEnter 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.product-card:active {
  transform: scale(0.97);
  box-shadow: var(--glass-shadow-sm);
}

.product-card__img {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  overflow: hidden;
  background: linear-gradient(135deg, var(--glass-bg-elevated), rgba(202, 138, 4, 0.04));
}

.product-card__img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--glass-transition-normal);
}

.product-card:active .product-card__img img {
  transform: scale(1.06);
}

.product-card__shimmer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(
    110deg,
    transparent 30%,
    rgba(255, 255, 255, 0.15) 50%,
    transparent 70%
  );
  transform: translateX(-100%);
  animation: shimmerSlide 4s ease-in-out infinite;
}

.product-card__info {
  padding: var(--glass-spacing-md);
}

.product-card__name {
  font-size: var(--glass-font-md);
  font-weight: 500;
  color: var(--glass-text);
  line-height: 1.45;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  min-height: 2.9em;
  margin-bottom: var(--glass-spacing-sm);
}

.product-card__price-row {
  display: flex;
  align-items: baseline;
  gap: var(--glass-spacing-sm);
}

.product-card__price {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-primary);
  font-family: var(--glass-font-family-heading);
}

.product-card__price .price-symbol {
  font-size: var(--glass-font-sm);
  margin-right: 1px;
}

.product-card__market {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
  text-decoration: line-through;
}
</style>
