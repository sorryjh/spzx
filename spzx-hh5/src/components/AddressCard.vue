<template>
  <div
    class="address-card glass-card"
    :class="{
      'address-card--selected': selected,
      'address-card--selectable': selectable
    }"
    @click="selectable && $emit('select', address)"
  >
    <div class="address-card__header">
      <div class="address-card__user">
        <span class="address-card__name">{{ address.name }}</span>
        <span class="address-card__phone">{{ address.phone }}</span>
      </div>
      <div v-if="address.isDefault === 1" class="address-card__tag glass-tag">
        默认
      </div>
    </div>

    <div class="address-card__addr">
      {{ fullAddress }}
    </div>

    <div class="address-card__actions">
      <div class="action-btn" @click.stop="$emit('edit', address)">
        <van-icon name="edit" size="16" />
        <span>编辑</span>
      </div>
      <div class="action-btn action-btn--danger" @click.stop="$emit('delete', address)">
        <van-icon name="delete-o" size="16" />
        <span>删除</span>
      </div>
    </div>

    <div v-if="selected" class="address-card__check-icon">
      <van-icon name="success" size="14" color="#fff" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Address {
  id?: number | string
  name: string
  phone: string
  provinceCode?: string
  cityCode?: string
  districtCode?: string
  province?: string
  city?: string
  district?: string
  address?: string
  fullAddress?: string
  isDefault?: number
  [key: string]: any
}

const props = withDefaults(defineProps<{
  address: Address
  selectable?: boolean
  selected?: boolean
}>(), {
  selectable: false,
  selected: false,
})

defineEmits<{
  select: [address: Address]
  edit: [address: Address]
  delete: [address: Address]
}>()

const fullAddress = computed(() => {
  if (props.address.fullAddress) return props.address.fullAddress
  const parts = [
    props.address.province,
    props.address.city,
    props.address.district,
    props.address.address,
  ].filter(Boolean)
  return parts.join('')
})
</script>

<style scoped>
.address-card {
  padding: var(--glass-spacing-lg);
  margin-bottom: var(--glass-spacing-md);
  position: relative;
  transition: all var(--glass-transition-spring);
  animation: fadeInUp 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.address-card--selectable {
  cursor: pointer;
}

.address-card--selectable:active {
  transform: scale(0.985);
}

.address-card--selected {
  border-color: rgba(202, 138, 4, 0.35);
  box-shadow: var(--glass-shadow-gold), 0 0 0 1px rgba(202, 138, 4, 0.12);
  background: linear-gradient(135deg, var(--glass-bg-card), rgba(202, 138, 4, 0.04));
}

.address-card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--glass-spacing-sm);
}

.address-card__user {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-md);
}

.address-card__name {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
  font-family: var(--glass-font-family-heading);
}

.address-card__phone {
  font-size: var(--glass-font-md);
  color: var(--glass-text-secondary);
  letter-spacing: 0.3px;
}

.address-card__addr {
  font-size: var(--glass-font-md);
  color: var(--glass-text-secondary);
  line-height: 1.6;
  margin-bottom: var(--glass-spacing-md);
}

.address-card__actions {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-lg);
  padding-top: var(--glass-spacing-md);
  border-top: 1px solid var(--glass-border-subtle);
}

.action-btn {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-xs);
  font-size: var(--glass-font-sm);
  color: var(--glass-text-muted);
  cursor: pointer;
  padding: var(--glass-spacing-xs) var(--glass-spacing-sm);
  border-radius: var(--glass-radius-sm);
  transition: all var(--glass-transition-fast);
}

.action-btn:active {
  background: rgba(0, 0, 0, 0.04);
  color: var(--glass-text-secondary);
}

.action-btn--danger:active {
  background: rgba(239, 68, 68, 0.08);
  color: #EF4444;
}

.address-card__check-icon {
  position: absolute;
  top: var(--glass-spacing-lg);
  right: var(--glass-spacing-lg);
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(202, 138, 4, 0.3);
  animation: scaleIn 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}
</style>
