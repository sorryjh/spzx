<template>
  <div class="address-page">
    <van-nav-bar title="地址管理" left-arrow @click-left="router.back()" />

    <div class="address-page__body">
      <div
        v-for="(addr, index) in addressList"
        :key="addr.id || index"
        class="address-item glass-card"
        :style="{ animationDelay: `${index * 0.06}s` }"
        @click="handleSelect(addr)"
      >
        <div class="address-item__content">
          <div class="address-item__header">
            <span class="address-item__name">{{ addr.name }}</span>
            <span class="address-item__phone">{{ addr.phone }}</span>
            <van-tag v-if="addr.isDefault === 1" type="primary" class="address-item__tag">默认</van-tag>
          </div>
          <div class="address-item__detail">
            {{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.address }}
          </div>
        </div>
        <div class="address-item__actions">
          <van-icon name="edit" size="18" color="var(--glass-text-muted)" @click.stop="openEdit(addr)" />
          <van-icon name="delete-o" size="18" color="var(--glass-text-muted)" @click.stop="handleDelete(addr.id)" />
        </div>
      </div>

      <van-empty v-if="!addressList.length" description="暂无收货地址" image="search" />
    </div>

    <div class="address-page__footer">
      <van-button type="primary" round block class="address-page__add-btn" @click="openAdd">
        <van-icon name="plus" /> 新增收货地址
      </van-button>
    </div>

    <van-popup v-model:show="showForm" position="bottom" round :style="{ maxHeight: '85vh' }">
      <div class="address-form">
        <div class="address-form__header">
          <span class="address-form__title">{{ isEditing ? '编辑地址' : '新增地址' }}</span>
          <van-icon name="cross" size="20" @click="showForm = false" />
        </div>

        <van-form @submit="onSubmit" class="address-form__body">
          <van-cell-group inset>
            <van-field
              v-model="form.name"
              label="收货人"
              placeholder="请输入收货人姓名"
              :rules="[{ required: true, message: '请输入收货人姓名' }]"
            />
            <van-field
              v-model="form.phone"
              label="手机号"
              type="tel"
              placeholder="请输入手机号"
              :rules="[{ required: true, message: '请输入手机号' }]"
            />
            <van-field
              v-model="areaText"
              is-link
              readonly
              label="所在地区"
              placeholder="请选择省/市/区"
              :rules="[{ required: true, message: '请选择地区' }]"
              @click="showArea = true"
            />
            <van-field
              v-model="form.address"
              label="详细地址"
              placeholder="小区/街道/门牌号等"
              :rules="[{ required: true, message: '请输入详细地址' }]"
            />
            <van-cell center title="设为默认地址">
              <template #right-icon>
                <van-switch v-model="isDefault" size="22" />
              </template>
            </van-cell>
          </van-cell-group>

          <div class="address-form__footer">
            <van-button type="primary" round block native-type="submit" :loading="submitting">
              保存
            </van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <van-popup v-model:show="showArea" position="bottom" round>
      <van-area
        :area-list="areaList"
        @confirm="onAreaConfirm"
        @cancel="showArea = false"
      />
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { areaList } from '@vant/area-data'
import { getAddressList, addAddress, updateAddress, deleteAddress } from '../api/address'

const router = useRouter()
const route = useRoute()
const isSelectMode = computed(() => route.query.select === '1')

const addressList = ref<any[]>([])
const showForm = ref(false)
const showArea = ref(false)
const isEditing = ref(false)
const submitting = ref(false)

const form = ref({
  id: undefined as number | undefined,
  name: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  address: '',
})
const isDefault = ref(false)

const areaText = computed(() => {
  if (form.value.province && form.value.city && form.value.district) {
    return `${form.value.province} ${form.value.city} ${form.value.district}`
  }
  return ''
})

function onAreaConfirm({ selectedOptions }: any) {
  form.value.province = selectedOptions[0]?.text || ''
  form.value.city = selectedOptions[1]?.text || ''
  form.value.district = selectedOptions[2]?.text || ''
  showArea.value = false
}

function openAdd() {
  isEditing.value = false
  form.value = { id: undefined, name: '', phone: '', province: '', city: '', district: '', address: '' }
  isDefault.value = false
  showForm.value = true
}

function openEdit(addr: any) {
  isEditing.value = true
  form.value = {
    id: addr.id,
    name: addr.name,
    phone: addr.phone,
    province: addr.province,
    city: addr.city,
    district: addr.district,
    address: addr.address,
  }
  isDefault.value = addr.isDefault === 1
  showForm.value = true
}

async function onSubmit() {
  submitting.value = true
  try {
    const data: Record<string, any> = {
      ...form.value,
      isDefault: isDefault.value ? 1 : 0,
    }
    if (isEditing.value) {
      await updateAddress(data)
      showToast('修改成功')
    } else {
      await addAddress(data)
      showToast('添加成功')
    }
    showForm.value = false
    await loadAddresses()
  } catch (e: any) {
    showToast(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: number) {
  try {
    await showConfirmDialog({ title: '删除地址', message: '确定删除该收货地址吗？' })
    await deleteAddress(id)
    showToast('已删除')
    await loadAddresses()
  } catch {}
}

function handleSelect(addr: any) {
  if (isSelectMode.value) {
    sessionStorage.setItem('selectedAddress', JSON.stringify(addr))
    router.back()
  }
}

async function loadAddresses() {
  try {
    const res = await getAddressList()
    addressList.value = Array.isArray(res) ? res : (res?.list || [])
  } catch {
    addressList.value = []
  }
}

onMounted(loadAddresses)
</script>

<style scoped>
.address-page {
  min-height: 100vh;
  background: var(--glass-bg);
  padding-bottom: 80px;
}

.address-page__body {
  padding: var(--glass-spacing-md);
  display: flex;
  flex-direction: column;
  gap: var(--glass-spacing-md);
}

.address-item {
  display: flex;
  align-items: center;
  padding: var(--glass-spacing-lg);
  cursor: pointer;
  transition: all var(--glass-transition-fast);
  animation: cardEnter 0.45s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.address-item:active {
  transform: scale(0.98);
}

.address-item__content {
  flex: 1;
  min-width: 0;
}

.address-item__header {
  display: flex;
  align-items: center;
  gap: var(--glass-spacing-sm);
  margin-bottom: var(--glass-spacing-xs);
}

.address-item__name {
  font-size: var(--glass-font-lg);
  font-weight: 700;
  color: var(--glass-text);
}

.address-item__phone {
  font-size: var(--glass-font-md);
  color: var(--glass-text-secondary);
}

.address-item__tag {
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  color: #fff;
  border: none;
}

.address-item__detail {
  font-size: var(--glass-font-md);
  color: var(--glass-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.address-item__actions {
  display: flex;
  gap: var(--glass-spacing-lg);
  flex-shrink: 0;
  margin-left: var(--glass-spacing-md);
}

.address-page__footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  padding: var(--glass-spacing-md) var(--glass-spacing-lg);
  padding-bottom: calc(var(--glass-spacing-md) + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.92);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  border-top: 1px solid var(--glass-border);
  box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.06);
}

.address-page__add-btn {
  height: 44px;
  font-size: var(--glass-font-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--glass-spacing-xs);
}

.address-form {
  padding: var(--glass-spacing-lg);
}

.address-form__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--glass-spacing-lg);
  padding: 0 var(--glass-spacing-xs);
}

.address-form__title {
  font-size: var(--glass-font-xl);
  font-weight: 700;
  color: var(--glass-text);
  font-family: var(--glass-font-family-heading);
}

.address-form__body {
  padding-bottom: var(--glass-spacing-lg);
}

.address-form__footer {
  padding: var(--glass-spacing-xl) var(--glass-spacing-md) 0;
}
</style>
