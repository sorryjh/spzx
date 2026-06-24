<template>
  <div class="category-page">
    <header class="category-header">
      <h1 class="category-header__title">商品分类</h1>
    </header>

    <div class="category-body">
      <aside class="sidebar">
        <div class="sidebar__inner">
          <div
            v-for="(cat, idx) in categoryTree"
            :key="cat.id"
            class="sidebar__item"
            :class="{ 'sidebar__item--active': activeId === cat.id }"
            :style="{ animationDelay: `${idx * 40}ms` }"
            @click="activeId = cat.id"
          >
            <span class="sidebar__dot" v-if="activeId === cat.id"></span>
            <span class="sidebar__label">{{ cat.name }}</span>
          </div>
        </div>
      </aside>

      <main class="content">
        <div class="content__inner" v-if="currentSubCategories.length">
          <div
            v-for="(sub, sIdx) in currentSubCategories"
            :key="sub.id"
            class="sub-group"
            :style="{ animationDelay: `${sIdx * 60}ms` }"
          >
            <h3 class="sub-group__title" @click="onSubCategoryClick(sub)">{{ sub.name }}</h3>
            <div class="sub-grid">
              <div
                v-for="(third, tIdx) in sub.children || []"
                :key="third.id"
                class="sub-card"
                :style="{ animationDelay: `${tIdx * 40}ms` }"
                @click="onThirdCategoryClick(third)"
              >
                <div class="sub-card__icon-wrap">
                  <img
                    v-if="third.imageUrl"
                    :src="resolveImgUrl(third.imageUrl)"
                    :alt="third.name"
                    class="sub-card__icon"
                    loading="lazy"
                  />
                  <span v-else class="sub-card__placeholder">{{ third.name.charAt(0) }}</span>
                </div>
                <span class="sub-card__name">{{ third.name }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="content__empty" v-else-if="!loading">
          <van-empty image="search" description="暂无分类" />
        </div>

        <div class="content__loading" v-if="loading">
          <van-loading type="spinner" color="#CA8A04" size="36" vertical>
            加载中...
          </van-loading>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getCategoryTree } from '@/api/product'
import { resolveImgUrl } from '@/utils'

interface CategoryNode {
  id: number
  name: string
  imageUrl?: string
  children?: CategoryNode[]
}

const router = useRouter()
const route = useRoute()
const loading = ref(true)
const categoryTree = ref<CategoryNode[]>([])
const activeId = ref<number>(0)

const currentSubCategories = computed(() => {
  const found = categoryTree.value.find(c => c.id === activeId.value)
  return found?.children || []
})

function onSubCategoryClick(cat: CategoryNode) {
  router.push(`/product/list?category2Id=${cat.id}`)
}

function onThirdCategoryClick(cat: CategoryNode) {
  router.push(`/product/list?category3Id=${cat.id}`)
}

async function loadData() {
  loading.value = true
  try {
    const res = await getCategoryTree()
    categoryTree.value = res || []
    if (categoryTree.value.length > 0) {
      const parentId = route.query.parentId
      if (parentId) {
        const found = categoryTree.value.find(c => c.id === Number(parentId))
        activeId.value = found ? found.id : categoryTree.value[0].id
      } else {
        activeId.value = categoryTree.value[0].id
      }
    }
  } catch (e) {
    console.error('Failed to load category tree:', e)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.category-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--glass-bg);
  padding-bottom: calc(70px + env(safe-area-inset-bottom));
}

.category-header {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 50px;
  background: rgba(250, 250, 249, 0.92);
  backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  border-bottom: 1px solid var(--glass-border-subtle);
}

.category-header__title {
  font-family: var(--glass-font-family-heading);
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
  letter-spacing: 1px;
}

.category-body {
  display: flex;
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.sidebar {
  flex-shrink: 0;
  width: 92px;
  background: rgba(245, 245, 244, 0.6);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-right: 1px solid var(--glass-border-subtle);
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  scrollbar-width: none;
}

.sidebar::-webkit-scrollbar {
  display: none;
}

.sidebar__inner {
  padding: 6px 0;
}

.sidebar__item {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 52px;
  padding: 0 8px;
  cursor: pointer;
  transition: all var(--glass-transition-fast);
  animation: staggerIn 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.sidebar__item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  bottom: 8px;
  width: 3px;
  border-radius: 0 3px 3px 0;
  background: transparent;
  transition: all var(--glass-transition-normal);
}

.sidebar__item--active::before {
  background: linear-gradient(180deg, #CA8A04, #EAB308);
  box-shadow: 0 0 8px rgba(202, 138, 4, 0.35);
}

.sidebar__item--active {
  background: var(--glass-bg-elevated);
}

.sidebar__item:active:not(.sidebar__item--active) {
  background: rgba(0, 0, 0, 0.03);
}

.sidebar__dot {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: #CA8A04;
  margin-right: 4px;
  flex-shrink: 0;
  animation: glassPulse 2s ease-in-out infinite;
}

.sidebar__label {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-secondary);
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: all var(--glass-transition-fast);
  line-height: 1;
  text-align: center;
}

.sidebar__item--active .sidebar__label {
  color: #CA8A04;
  font-weight: 700;
  font-size: var(--glass-font-md);
}

.content {
  flex: 1;
  min-width: 0;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  scrollbar-width: none;
}

.content::-webkit-scrollbar {
  display: none;
}

.content__inner {
  padding: 16px 12px 20px;
}

.sub-group {
  margin-bottom: 20px;
  animation: staggerIn 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.sub-group__title {
  font-family: var(--glass-font-family-heading);
  font-size: var(--glass-font-md);
  font-weight: 700;
  color: var(--glass-text);
  margin: 0 0 12px;
  padding: 0 4px;
  cursor: pointer;
  transition: color var(--glass-transition-fast);
}

.sub-group__title:active {
  color: var(--glass-primary);
}

.sub-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.sub-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 14px 6px;
  background: var(--glass-bg-card);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid var(--glass-border);
  border-radius: var(--glass-radius-md);
  box-shadow: var(--glass-shadow-sm), inset 0 1px 0 rgba(255, 255, 255, 0.8);
  cursor: pointer;
  animation: cardEnter 0.45s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
  transition: all var(--glass-transition-normal);
}

.sub-card:active {
  transform: scale(0.95);
  box-shadow: var(--glass-shadow-gold);
  border-color: rgba(202, 138, 4, 0.3);
}

.sub-card__icon-wrap {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--glass-radius-sm);
  background: linear-gradient(135deg, rgba(202, 138, 4, 0.06), rgba(202, 138, 4, 0.02));
  overflow: hidden;
  transition: all var(--glass-transition-normal);
}

.sub-card:active .sub-card__icon-wrap {
  background: linear-gradient(135deg, rgba(202, 138, 4, 0.12), rgba(202, 138, 4, 0.06));
}

.sub-card__icon {
  width: 28px;
  height: 28px;
  object-fit: contain;
}

.sub-card__placeholder {
  font-size: 16px;
  font-weight: 700;
  color: var(--glass-primary);
}

.sub-card__name {
  font-size: var(--glass-font-xs);
  color: var(--glass-text-secondary);
  font-weight: 600;
  text-align: center;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-all;
}

.content__empty {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
}

.content__loading {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
}
</style>
