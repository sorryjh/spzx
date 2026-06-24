<template>
  <div class="product-list-page">
    <van-nav-bar title="商品列表" left-arrow @click-left="router.back()" />

    <div class="filter-bar">
      <div
        v-for="item in filterOptions"
        :key="item.value"
        class="filter-item"
        :class="{ 'filter-item--active': activeFilter === item.value }"
        @click="setFilter(item.value)"
      >
        <span>{{ item.label }}</span>
        <template v-if="item.value === 'price'">
          <div class="sort-arrows">
            <van-icon
              name="arrow-up"
              :class="{ 'arrow-active': activeFilter === 'price' && priceSort === 'asc' }"
              size="10"
            />
            <van-icon
              name="arrow-down"
              :class="{ 'arrow-active': activeFilter === 'price' && priceSort === 'desc' }"
              size="10"
            />
          </div>
        </template>
      </div>
    </div>

    <div class="product-content">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="loadMore"
      >
        <div class="product-grid">
          <div
            v-for="(item, index) in productList"
            :key="item.id || index"
            class="product-card"
            :style="{ animationDelay: `${(index % 6) * 60}ms` }"
            @click="goDetail(item)"
          >
            <div class="product-card__image">
              <img :src="resolveImgUrl(item.thumbImg)" :alt="item.skuName" loading="lazy" />
            </div>
            <div class="product-card__info">
              <p class="product-card__name">{{ item.skuName }}</p>
              <div class="product-card__bottom">
                <span class="product-card__price">
                  <em>¥</em>{{ formatPriceValue(item.salePrice) }}
                </span>
                <span v-if="item.marketPrice" class="product-card__sales">¥{{ item.marketPrice }}</span>
              </div>
            </div>
          </div>
        </div>
      </van-list>

      <div v-if="!loading && productList.length === 0" class="empty-state">
        <van-icon name="search" size="48" color="var(--glass-text-muted)" />
        <p>暂无相关商品</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onActivated } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getProductList } from '../api/product'
import { resolveImgUrl } from '../utils'

const router = useRouter()
const route = useRoute()

interface FilterOption {
  label: string
  value: string
}

const filterOptions: FilterOption[] = [
  { label: '综合', value: 'default' },
  { label: '价格', value: 'price' },
  { label: '销量', value: 'sale' },
  { label: '新品', value: 'new' },
]

const activeFilter = ref('default')
const priceSort = ref<'asc' | 'desc'>('asc')
const productList = ref<any[]>([])
const loading = ref(false)
const finished = ref(false)
const page = ref(1)
const limit = 10

function formatPriceValue(price: number | string): string {
  const num = typeof price === 'string' ? parseFloat(price) : price
  if (isNaN(num)) return '0.00'
  return num.toFixed(2)
}

function buildParams(): Record<string, any> {
  const params: Record<string, any> = {}
  const query = route.query

  if (query.category1Id) params.category1Id = query.category1Id
  if (query.category2Id) params.category2Id = query.category2Id
  if (query.category3Id) params.category3Id = query.category3Id
  if (query.brandId) params.brandId = query.brandId
  if (query.keyword) params.keyword = query.keyword

  switch (activeFilter.value) {
    case 'price':
      params.order = priceSort.value === 'asc' ? 2 : 3
      break
    case 'sale':
      params.order = 4
      break
    case 'new':
      params.order = 5
      break
    default:
      params.order = 1
  }

  return params
}

function setFilter(value: string) {
  if (value === 'price' && activeFilter.value === 'price') {
    priceSort.value = priceSort.value === 'asc' ? 'desc' : 'asc'
  } else {
    activeFilter.value = value
    if (value === 'price') priceSort.value = 'asc'
  }
  resetAndLoad()
}

function resetAndLoad() {
  page.value = 1
  finished.value = false
  productList.value = []
  loadMore()
}

async function loadMore() {
  if (loading.value) return
  loading.value = true
  try {
    const params = buildParams()
    const res = await getProductList(page.value, limit, params)
    const list = Array.isArray(res) ? res : (res?.records || res?.list || [])
    if (page.value === 1) {
      productList.value = list
    } else {
      productList.value.push(...list)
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
  }
}

function goDetail(item: any) {
  router.push({ path: `/product/${item.id}` })
}

watch(
  () => route.query,
  () => {
    resetAndLoad()
  },
  { deep: true }
)

onMounted(() => {
  resetAndLoad()
})

onActivated(() => {
  if (productList.value.length === 0) {
    resetAndLoad()
  }
})
</script>

<style scoped>
.product-list-page {
  min-height: 100vh;
  background: var(--glass-bg);
}

.filter-bar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-around;
  height: 44px;
  background: rgba(250, 250, 249, 0.92);
  -webkit-backdrop-filter: blur(var(--glass-blur)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur)) saturate(1.6);
  border-bottom: 1px solid var(--glass-border-subtle);
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: var(--glass-font-md);
  font-weight: 500;
  color: var(--glass-text-secondary);
  padding: 6px 8px;
  border-radius: var(--glass-radius-sm);
  transition: all var(--glass-transition-fast);
  cursor: pointer;
}

.filter-item--active {
  color: var(--glass-primary);
  font-weight: 700;
}

.sort-arrows {
  display: flex;
  flex-direction: column;
  line-height: 1;
  gap: 0;
}

.sort-arrows .van-icon {
  color: var(--glass-text-muted);
  transition: color var(--glass-transition-fast);
}

.sort-arrows .arrow-active {
  color: var(--glass-primary);
}

.product-content {
  padding: var(--glass-spacing-md);
  padding-bottom: calc(var(--glass-spacing-md) + env(safe-area-inset-bottom));
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--glass-spacing-md);
}

.product-card {
  background: var(--glass-bg-card);
  -webkit-backdrop-filter: blur(var(--glass-blur)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur)) saturate(1.6);
  border: 1px solid var(--glass-border);
  border-radius: var(--glass-radius-md);
  box-shadow: var(--glass-shadow-sm), inset 0 1px 0 rgba(255, 255, 255, 0.9);
  overflow: hidden;
  animation: cardEnter 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
  transition: transform var(--glass-transition-spring);
}

.product-card:active {
  transform: scale(0.97);
}

.product-card__image {
  position: relative;
  width: 100%;
  padding-top: 100%;
  background: linear-gradient(135deg, #f5f5f4, #e7e5e4);
  overflow: hidden;
}

.product-card__image img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.product-card:active .product-card__image img {
  transform: scale(1.05);
}

.product-card__info {
  padding: var(--glass-spacing-md);
}

.product-card__name {
  font-size: var(--glass-font-sm);
  font-weight: 500;
  color: var(--glass-text);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  min-height: 2.8em;
  margin-bottom: var(--glass-spacing-sm);
}

.product-card__bottom {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.product-card__price {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-primary);
  font-family: var(--glass-font-family-heading);
}

.product-card__price em {
  font-size: var(--glass-font-xs);
  font-style: normal;
  margin-right: 1px;
}

.product-card__sales {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--glass-spacing-lg);
  padding: 80px 0;
  color: var(--glass-text-muted);
  font-size: var(--glass-font-md);
}
</style>
