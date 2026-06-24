<template>
  <div class="register-page">
    <header class="register-header">
      <button class="register-header__back" @click="router.back()">
        <van-icon name="arrow-left" size="20" />
      </button>
      <h1 class="register-header__title">创建账号</h1>
      <div class="register-header__spacer"></div>
    </header>

    <div class="register-content">
      <div class="register-illustration">
        <div class="register-illustration__circle">
          <van-icon name="edit" size="32" color="#CA8A04" />
        </div>
        <p class="register-illustration__text">加入尚品优选，开启品质生活</p>
      </div>

      <div class="register-form glass-card">
        <div class="register-field">
          <van-icon name="phone-o" class="register-field__icon" />
          <input
            v-model="form.phone"
            type="tel"
            class="register-field__input"
            placeholder="请输入手机号"
            maxlength="11"
          />
        </div>

        <div class="register-field register-field--sms">
          <van-icon name="shield-o" class="register-field__icon" />
          <input
            v-model="form.code"
            type="text"
            class="register-field__input"
            placeholder="请输入验证码"
            maxlength="6"
          />
          <button
            class="sms-btn"
            :disabled="countdown > 0"
            @click="onSendCode"
          >
            {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
          </button>
        </div>

        <div class="register-field">
          <van-icon name="user-o" class="register-field__icon" />
          <input
            v-model="form.username"
            type="text"
            class="register-field__input"
            placeholder="请输入用户名"
          />
        </div>

        <div class="register-field">
          <van-icon name="lock" class="register-field__icon" />
          <input
            v-model="form.password"
            type="password"
            class="register-field__input"
            placeholder="请输入密码"
          />
        </div>

        <button
          class="glass-btn register-btn"
          :disabled="submitting"
          @click="onRegister"
        >
          <van-loading v-if="submitting" size="20" color="#fff" />
          <span v-else>注 册</span>
        </button>

        <div class="register-links">
          <router-link to="/login" class="register-links__item">
            已有账号？<span class="register-links__highlight">去登录</span>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useUserStore } from '../store/user'
import { sendSmsCode } from '../api/user'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({
  phone: '',
  code: '',
  username: '',
  password: '',
})
const submitting = ref(false)
const countdown = ref(0)
let timer: ReturnType<typeof setInterval> | null = null

function onSendCode() {
  if (countdown.value > 0) return
  if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    showToast('请输入正确的手机号')
    return
  }
  sendSmsCode(form.phone)
    .then(() => {
      showToast({ message: '验证码已发送', type: 'success' })
      countdown.value = 60
      timer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(timer!)
          timer = null
        }
      }, 1000)
    })
    .catch((err: any) => {
      showToast(err?.message || '发送失败')
    })
}

async function onRegister() {
  if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    showToast('请输入正确的手机号')
    return
  }
  if (!form.code.trim()) {
    showToast('请输入验证码')
    return
  }
  if (!form.username.trim()) {
    showToast('请输入用户名')
    return
  }
  if (!form.password.trim()) {
    showToast('请输入密码')
    return
  }
  submitting.value = true
  try {
    await userStore.register({
      username: form.username,
      password: form.password,
      phone: form.phone,
      code: form.code,
    })
    showToast({ message: '注册成功', type: 'success' })
    router.replace('/login')
  } catch (err: any) {
    showToast(err?.message || '注册失败')
  } finally {
    submitting.value = false
  }
}

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  background: var(--glass-bg);
}

.register-header {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: rgba(250, 250, 249, 0.92);
  -webkit-backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  backdrop-filter: blur(var(--glass-blur-heavy)) saturate(1.6);
  border-bottom: 1px solid var(--glass-border-subtle);
}

.register-header__back {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  color: var(--glass-text);
  transition: background var(--glass-transition-fast);
}

.register-header__back:active {
  background: rgba(0, 0, 0, 0.04);
}

.register-header__title {
  font-family: var(--glass-font-family-heading);
  font-size: var(--glass-font-xl);
  font-weight: 700;
  color: var(--glass-text);
}

.register-header__spacer {
  width: 36px;
}

.register-content {
  padding: 24px 20px 40px;
  animation: fadeInUp 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.register-illustration {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 32px;
}

.register-illustration__circle {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(202, 138, 4, 0.1), rgba(202, 138, 4, 0.04));
  border: 2px solid rgba(202, 138, 4, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 14px;
  animation: goldGlow 3s ease-in-out infinite;
}

.register-illustration__text {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-secondary);
  letter-spacing: 1px;
}

.register-form {
  padding: 28px 20px;
  border-radius: var(--glass-radius-xl);
}

.register-field {
  position: relative;
  margin-bottom: 16px;
}

.register-field--sms {
  display: flex;
  align-items: center;
  gap: 10px;
}

.register-field--sms .register-field__input {
  flex: 1;
}

.register-field__icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 18px;
  color: var(--glass-primary);
  z-index: 1;
}

.register-field__input {
  width: 100%;
  height: 52px;
  border: 1px solid rgba(202, 138, 4, 0.12);
  border-radius: var(--glass-radius-md);
  background: var(--glass-bg-elevated);
  -webkit-backdrop-filter: blur(12px);
  backdrop-filter: blur(12px);
  padding: 0 16px 0 48px;
  font-size: var(--glass-font-lg);
  color: var(--glass-text);
  outline: none;
  transition: all var(--glass-transition-normal);
  box-sizing: border-box;
}

.register-field__input::placeholder {
  color: var(--glass-text-muted);
}

.register-field__input:focus {
  border-color: rgba(202, 138, 4, 0.4);
  box-shadow: 0 0 0 3px rgba(202, 138, 4, 0.08);
}

.sms-btn {
  flex-shrink: 0;
  height: 52px;
  padding: 0 16px;
  border: 1.5px solid var(--glass-primary);
  border-radius: var(--glass-radius-md);
  background: transparent;
  color: var(--glass-primary);
  font-size: var(--glass-font-sm);
  font-weight: 700;
  white-space: nowrap;
  transition: all var(--glass-transition-fast);
}

.sms-btn:active:not(:disabled) {
  background: rgba(202, 138, 4, 0.08);
}

.sms-btn:disabled {
  border-color: var(--glass-text-muted);
  color: var(--glass-text-muted);
}

.register-btn {
  width: 100%;
  margin-top: 8px;
}

.register-links {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.register-links__item {
  font-size: var(--glass-font-sm);
  color: var(--glass-text-secondary);
  text-decoration: none;
  transition: color var(--glass-transition-fast);
}

.register-links__highlight {
  color: var(--glass-primary);
  font-weight: 600;
}
</style>
