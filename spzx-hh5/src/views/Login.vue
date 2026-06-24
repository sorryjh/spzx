<template>
  <div class="login-page">
    <div class="login-bg">
      <div class="glow-orb glow-orb--1"></div>
      <div class="glow-orb glow-orb--2"></div>
      <div class="glow-orb glow-orb--3"></div>
    </div>

    <div class="login-content">
      <div class="login-logo">
        <div class="login-logo__circle">
          <van-icon name="gem-o" size="36" color="#CA8A04" />
        </div>
        <h1 class="login-logo__name">尚品优选</h1>
        <p class="login-logo__slogan">品质生活 · 优选好物</p>
      </div>

      <div class="login-form glass-card-dark">
        <div class="login-field">
          <van-icon name="user-o" class="login-field__icon" />
          <input
            v-model="form.username"
            type="text"
            class="login-field__input"
            placeholder="请输入用户名"
          />
        </div>
        <div class="login-field">
          <van-icon name="lock" class="login-field__icon" />
          <input
            v-model="form.password"
            type="password"
            class="login-field__input"
            placeholder="请输入密码"
          />
        </div>

        <button
          class="login-btn"
          :class="{ 'login-btn--loading': submitting }"
          :disabled="submitting"
          @click="onLogin"
        >
          <van-loading v-if="submitting" size="20" color="#fff" />
          <span v-else>登 录</span>
        </button>

        <div class="login-links">
          <router-link to="/register" class="login-links__item">
            还没有账号？<span class="login-links__highlight">立即注册</span>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { useUserStore } from '../store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const form = reactive({ username: '', password: '' })
const submitting = ref(false)

async function onLogin() {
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
    await userStore.login({ username: form.username, password: form.password })
    showToast({ message: '登录成功', type: 'success' })
    const redirect = (route.query.redirect as string) || '/'
    router.replace(redirect)
  } catch (err: any) {
    showToast(err?.message || '登录失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: var(--glass-bg-dark);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
  z-index: 0;
}

.glow-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.4;
  animation: orbFloat 8s ease-in-out infinite;
}

.glow-orb--1 {
  width: 240px;
  height: 240px;
  background: radial-gradient(circle, rgba(202, 138, 4, 0.5), transparent 70%);
  top: -60px;
  right: -40px;
  animation-duration: 7s;
}

.glow-orb--2 {
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(234, 179, 8, 0.3), transparent 70%);
  bottom: 10%;
  left: -60px;
  animation-duration: 10s;
  animation-delay: -3s;
}

.glow-orb--3 {
  width: 160px;
  height: 160px;
  background: radial-gradient(circle, rgba(202, 138, 4, 0.25), transparent 70%);
  top: 40%;
  right: -30px;
  animation-duration: 12s;
  animation-delay: -5s;
}

@keyframes orbFloat {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(20px, -30px) scale(1.1); }
  50% { transform: translate(-15px, 20px) scale(0.95); }
  75% { transform: translate(25px, 10px) scale(1.05); }
}

.login-content {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 380px;
  padding: 0 28px;
  animation: fadeInUp 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275) both;
}

.login-logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 40px;
}

.login-logo__circle {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(202, 138, 4, 0.12);
  border: 2px solid rgba(202, 138, 4, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
  animation: goldGlow 3s ease-in-out infinite, floatSlow 4s ease-in-out infinite;
}

.login-logo__name {
  font-family: var(--glass-font-family-heading);
  font-size: var(--glass-font-xxl);
  font-weight: 700;
  color: var(--glass-text-white);
  letter-spacing: 4px;
}

.login-logo__slogan {
  font-size: var(--glass-font-sm);
  color: rgba(255, 255, 255, 0.45);
  margin-top: 6px;
  letter-spacing: 2px;
}

.login-form {
  padding: 32px 24px;
  border-radius: var(--glass-radius-xl);
}

.login-field {
  position: relative;
  margin-bottom: 18px;
}

.login-field__icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 18px;
  color: var(--glass-primary);
  z-index: 1;
}

.login-field__input {
  width: 100%;
  height: 52px;
  border: 1px solid rgba(202, 138, 4, 0.15);
  border-radius: var(--glass-radius-md);
  background: rgba(255, 255, 255, 0.06);
  padding: 0 16px 0 48px;
  font-size: var(--glass-font-lg);
  color: var(--glass-text-white);
  outline: none;
  transition: all var(--glass-transition-normal);
  box-sizing: border-box;
}

.login-field__input::placeholder {
  color: rgba(255, 255, 255, 0.3);
}

.login-field__input:focus {
  border-color: rgba(202, 138, 4, 0.5);
  box-shadow: 0 0 0 3px rgba(202, 138, 4, 0.12);
  background: rgba(255, 255, 255, 0.1);
}

.login-btn {
  width: 100%;
  height: 52px;
  border: none;
  border-radius: var(--glass-radius-round);
  background: linear-gradient(135deg, var(--glass-primary), var(--glass-primary-dark));
  color: #fff;
  font-size: var(--glass-font-lg);
  font-weight: 700;
  cursor: pointer;
  box-shadow: var(--glass-shadow-gold);
  transition: all var(--glass-transition-spring);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 8px;
  letter-spacing: 8px;
}

.login-btn::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.25), transparent);
  animation: shimmerSlide 2.5s ease-in-out infinite;
}

.login-btn:active:not(:disabled) {
  transform: scale(0.96);
  box-shadow: 0 2px 12px rgba(202, 138, 4, 0.2);
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.login-btn--loading::after {
  display: none;
}

.login-links {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.login-links__item {
  font-size: var(--glass-font-sm);
  color: rgba(255, 255, 255, 0.45);
  text-decoration: none;
  transition: color var(--glass-transition-fast);
}

.login-links__highlight {
  color: var(--glass-primary-light);
  font-weight: 600;
}
</style>
