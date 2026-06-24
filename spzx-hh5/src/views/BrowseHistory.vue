<template>
  <div class="history-page">
    <header class="page-header">
      <div class="page-header__back" @click="router.back()">
        <van-icon name="arrow-left" size="20" />
      </div>
      <h1 class="page-header__title">浏览历史</h1>
      <div class="page-header__right"></div>
    </header>

    <div v-if="loading" class="loading-state">
      <van-loading type="spinner" color="var(--glass-primary)" size="40" />
    </div>

    <div v-else-if="list.length === 0" class="empty-state">
      <van-icon name="browsing-history-o" size="64" color="var(--glass-text-muted)" />
      <p class="empty-state__text">暂无浏览记录</p>
      <button class="glass-btn empty-state__btn" @click="router.push('/')">去逛逛</button>
    </div>

    <div v-else class="history-list">
      <div
        v-for="item in list"
        :key="item.id"
        class="history-item glass-card"
        @click="goDetail(item.skuId)"
      >
        <img
          :src="resolveImgUrl(item.thumbImg)"
          :alt="item.skuName"
          class="history-item__img"
        />
        <div class="history-item__info">
          <p class="history-item__name">{{ item.skuName }}</p>
          <div class="history-item__bottom">
            <span class="history-item__price">¥{{ item.salePrice }}</span>
            <span class="history-item__time">{{ formatTime(item.createTime) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getBrowseHistoryList } from '../api/browseHistory'
import { getProductDetail } from '../api/product'
import { resolveImgUrl } from '../utils'

const router = useRouter()
const loading = ref(true)
const list = ref<any[]>([])

function formatTime(time: string): string {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}小时前`
  const days = Math.floor(hours / 24)
  if (days < 30) return `${days}天前`
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${month}-${day}`
}

async function loadList() {
  loading.value = true
  try {
    const res = await getBrowseHistoryList()
    const histories = Array.isArray(res) ? res : []
    const enriched = await Promise.all(
      histories.map(async (item: any) => {
        try {
          const detail = await getProductDetail(item.skuId)
          return {
            ...item,
            skuName: detail?.productSku?.skuName || '',
            thumbImg: detail?.productSku?.thumbImg || '',
            salePrice: detail?.productSku?.salePrice || 0,
          }
        } catch {
          return { ...item, skuName: '商品信息加载失败', thumbImg: '', salePrice: 0 }
        }
      })
    )
    list.value = enriched
  } catch {
    list.value = []
  } finally {
    loading.value = false
  }
}

function goDetail(skuId: number) {
  router.push(`/product/${skuId}`)
}

onMounted(loadList)
</script>

<style scoped>
.history-page {
  min-height: 100vh;
  background: var(--glass-bg);
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 50px;
  padding: 0 16px;
  background: var(--glass-bg-card);
  backdrop-filter: blur(var(--glass-blur));
  -webkit-backdrop-filter: blur(var(--glass-blur));
  border-bottom: 1px solid var(--glass-border);
  position: sticky;
  top: 0;
  z-index: 10;
}

.page-header__back {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--glass-text);
}

.page-header__title {
  font-family: var(--glass-font-family-heading);
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
}

.page-header__right {
  width: 40px;
}

.loading-state {
  display: flex;
  justify-content: center;
  padding-top: 120px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding-top: 120px;
}

.empty-state__text {
  font-size: var(--glass-font-md);
  color: var(--glass-text-muted);
}

.empty-state__btn {
  margin-top: 8px;
  padding: 0 32px;
  height: 40px;
}

.history-list {
  padding: 12px 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  border-radius: var(--glass-radius-lg);
  cursor: pointer;
  transition: all var(--glass-transition-fast);
}

.history-item:active {
  transform: scale(0.98);
}

.history-item__img {
  width: 80px;
  height: 80px;
  border-radius: var(--glass-radius-md);
  object-fit: cover;
  background: linear-gradient(135deg, #F5F5F4, #E7E5E4);
  flex-shrink: 0;
}

.history-item__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.history-item__name {
  font-size: var(--glass-font-md);
  font-weight: 600;
  color: var(--glass-text);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.history-item__bottom {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.history-item__price {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-primary);
  font-family: var(--glass-font-family-heading);
}

.history-item__time {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-muted);
}
</style>
