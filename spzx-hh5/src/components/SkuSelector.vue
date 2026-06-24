<template>
  <div class="sku-selector">
    <div v-for="group in specValueList" :key="group.specName" class="spec-group">
      <div class="spec-group__title">{{ group.specName }}</div>
      <div class="spec-group__options">
        <button
          v-for="opt in group.specValue"
          :key="opt.id || opt.valueName"
          class="spec-btn"
          :class="{
            'spec-btn--active': selectedSpecs[group.specName] === opt.valueName,
            'spec-btn--disabled': !isOptionAvailable(group.specName, opt.valueName)
          }"
          @click="selectSpec(group.specName, opt.valueName)"
        >
          {{ opt.valueName }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, reactive } from 'vue'

interface SpecOption {
  id?: number | string
  valueName: string
  [key: string]: any
}

interface SpecGroup {
  specName: string
  specValue: SpecOption[]
}

interface SkuSpecValue {
  skuId: number | string
  specValueList: { specName: string; valueName: string }[]
}

const props = defineProps<{
  specValueList: SpecGroup[]
  skuSpecValueMap: Record<string, SkuSpecValue>
  currentSkuId?: number | string
}>()

const emit = defineEmits<{
  select: [skuId: number | string]
}>()

const selectedSpecs = reactive<Record<string, string>>({})

function initSelectedSpecs() {
  if (props.currentSkuId && props.skuSpecValueMap) {
    const skuKey = String(props.currentSkuId)
    const skuData = props.skuSpecValueMap[skuKey]
    if (skuData?.specValueList) {
      for (const sv of skuData.specValueList) {
        selectedSpecs[sv.specName] = sv.valueName
      }
      return
    }
  }

  for (const group of props.specValueList) {
    if (group.specValue.length > 0 && !selectedSpecs[group.specName]) {
      selectedSpecs[group.specName] = group.specValue[0].valueName
    }
  }
}

initSelectedSpecs()

watch(
  () => props.currentSkuId,
  () => {
    for (const key of Object.keys(selectedSpecs)) {
      delete selectedSpecs[key]
    }
    initSelectedSpecs()
  }
)

function selectSpec(specName: string, valueName: string) {
  if (selectedSpecs[specName] === valueName) return
  selectedSpecs[specName] = valueName
  matchSku()
}

function matchSku() {
  const selectedEntries = Object.entries(selectedSpecs)
  if (selectedEntries.length === 0) return

  for (const [skuKey, skuData] of Object.entries(props.skuSpecValueMap)) {
    const svList = skuData.specValueList || []
    const allMatch = selectedEntries.every(([specName, valueName]) =>
      svList.some(sv => sv.specName === specName && sv.valueName === valueName)
    )
    if (allMatch && svList.length === selectedEntries.length) {
      emit('select', skuData.skuId)
      return
    }
  }
}

function isOptionAvailable(specName: string, valueName: string): boolean {
  const testSpecs = { ...selectedSpecs, [specName]: valueName }
  const entries = Object.entries(testSpecs)

  for (const skuData of Object.values(props.skuSpecValueMap)) {
    const svList = skuData.specValueList || []
    const matchCount = entries.filter(([sn, vn]) =>
      svList.some(sv => sv.specName === sn && sv.valueName === vn)
    ).length
    if (matchCount === entries.length) return true
  }

  return false
}

function reset() {
  for (const key of Object.keys(selectedSpecs)) {
    delete selectedSpecs[key]
  }
  for (const group of props.specValueList) {
    if (group.specValue.length > 0) {
      selectedSpecs[group.specName] = group.specValue[0].valueName
    }
  }
  matchSku()
}

defineExpose({ reset })
</script>

<style scoped>
.sku-selector {
  display: flex;
  flex-direction: column;
  gap: var(--glass-spacing-lg);
}

.spec-group__title {
  font-size: var(--glass-font-md);
  font-weight: 700;
  color: var(--glass-text);
  margin-bottom: var(--glass-spacing-sm);
  font-family: var(--glass-font-family-heading);
}

.spec-group__options {
  display: flex;
  flex-wrap: wrap;
  gap: var(--glass-spacing-sm);
}

.spec-btn {
  padding: 8px 18px;
  border: 1.5px solid var(--glass-border);
  border-radius: var(--glass-radius-round);
  background: var(--glass-bg-elevated);
  -webkit-backdrop-filter: blur(12px);
  backdrop-filter: blur(12px);
  font-size: var(--glass-font-md);
  font-weight: 500;
  color: var(--glass-text-secondary);
  cursor: pointer;
  transition: all var(--glass-transition-spring);
  white-space: nowrap;
}

.spec-btn:active {
  transform: scale(0.95);
}

.spec-btn--active {
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  border-color: transparent;
  color: #fff;
  font-weight: 700;
  box-shadow: var(--glass-shadow-gold);
}

.spec-btn--active:active {
  background: linear-gradient(135deg, var(--glass-primary-dark), var(--glass-primary));
  color: #fff;
}

.spec-btn--disabled {
  opacity: 0.35;
  cursor: not-allowed;
  pointer-events: none;
}
</style>
